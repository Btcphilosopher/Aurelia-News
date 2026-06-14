package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AureliaViewModel(private val repository: AureliaRepository) : ViewModel() {

    // Current Screen Navigation state
    private val _currentScreen = MutableStateFlow<AureliaScreen>(AureliaScreen.Feed)
    val currentScreen: StateFlow<AureliaScreen> = _currentScreen.asStateFlow()

    // Active reading article
    private val _selectedNewsId = MutableStateFlow<String?>(null)
    val selectedNewsId: StateFlow<String?> = _selectedNewsId.asStateFlow()

    // Active Category Filter for feed
    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Live search query for feed & vault
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // User Sovereign Identity and balance states
    private val _walletBalance = MutableStateFlow(100.00)
    val walletBalance: StateFlow<Double> = _walletBalance.asStateFlow()

    private val _userIdentity = MutableStateFlow<Map<String, String>>(emptyMap())
    val userIdentity: StateFlow<Map<String, String>> = _userIdentity.asStateFlow()

    // Flow states from DB
    val newsList: StateFlow<List<NewsEntity>> = repository.allNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultEntries: StateFlow<List<VaultEntity>> = repository.allVaultEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val systemLogs: StateFlow<List<AccessLogEntity>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publisherList: StateFlow<List<PublisherEntity>> = repository.allPublishers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered lists mapping live searches & categories
    val filteredNews: StateFlow<List<NewsEntity>> = combine(newsList, _selectedCategory, _searchQuery) { list, cat, query ->
        list.filter { news ->
            val matchCat = (cat == "ALL") || (news.category.equals(cat, ignoreCase = true))
            val matchQuery = query.isEmpty() || 
                    news.headline.contains(query, ignoreCase = true) || 
                    news.body.contains(query, ignoreCase = true) || 
                    news.summary.contains(query, ignoreCase = true)
            matchCat && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Saved Vault items mapped into fully loaded news objects
    val savedNewsItems: StateFlow<List<Pair<NewsEntity, VaultEntity>>> = combine(newsList, vaultEntries) { news, vaults ->
        vaults.filter { it.isSavedPermanently || it.isUnlocked }.mapNotNull { vault ->
            val matchingNews = news.find { it.newsId == vault.newsId }
            if (matchingNews != null) Pair(matchingNews, vault) else null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Detailed model of selected article, combining content and specific user vault state
    val selectedArticleDetails: StateFlow<Pair<NewsEntity, VaultEntity?>?> = combine(newsList, vaultEntries, _selectedNewsId) { news, vaults, selectedId ->
        if (selectedId == null) return@combine null
        val article = news.find { it.newsId == selectedId } ?: return@combine null
        val vault = vaults.find { it.newsId == selectedId }
        Pair(article, vault)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            // Auto initialize database models and defaults
            repository.initializeDatabaseIfNeeded()
            refreshWalletState()
        }
    }

    // Navigation setters
    fun navigateTo(screen: AureliaScreen) {
        _currentScreen.value = screen
        if (screen != AureliaScreen.ArticleDetail) {
            _selectedNewsId.value = null
        }
    }

    fun selectArticle(newsId: String) {
        _selectedNewsId.value = newsId
        navigateTo(AureliaScreen.ArticleDetail)
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Refresh wallet configurations
    suspend fun refreshWalletState() {
        _walletBalance.value = repository.getWalletBalance()
        _userIdentity.value = repository.getUserIdentity()
    }

    // Execute Article Micropayment Unlock
    fun unlockArticle(newsId: String) {
        viewModelScope.launch {
            val success = repository.executePaymentUnlock(newsId)
            if (success) {
                refreshWalletState()
            }
        }
    }

    // Free Tips to publishers
    fun tipPublisher(publisherId: String, amount: Double) {
        viewModelScope.launch {
            val balance = repository.getWalletBalance()
            if (balance >= amount) {
                repository.setWalletBalance(balance - amount)
                refreshWalletState()
                
                // Add log records showing sovereign lightning batched payments
                val pub = publisherList.value.find { it.publisherId == publisherId }
                repository.saveToVaultPermanently("SYSTEM", false) // triggers mock update or write logs
                
                // Insert direct log inside Database for transparency
                AureliaDatabase.getDatabase(null ?: return@launch).logDao().insertLog(
                    AccessLogEntity(
                        newsId = publisherId,
                        action = "UNLOCK",
                        details = "Dispatched instant micropayment Tip of $amount AURA to ${pub?.name ?: publisherId}."
                    )
                )
            }
        }
    }

    // Add credits (AURA Native Faucet to keep app interactive)
    fun requestFaucetCredits() {
        viewModelScope.launch {
            val balance = repository.getWalletBalance()
            repository.setWalletBalance(balance + 20.00)
            refreshWalletState()
            
            AureliaDatabase.getDatabase(null ?: return@launch).logDao().insertLog(
                AccessLogEntity(
                    newsId = "AURA_FAUCET",
                    action = "SYNC",
                    details = "Requested sovereign node credit faucet: Loaded +20.00 AURA into Vault Address."
                )
            )
        }
    }

    // Save/Archive Toggle inside user vault
    fun toggleVaultSaved(newsId: String, isCurrentlySaved: Boolean) {
        viewModelScope.launch {
            repository.saveToVaultPermanently(newsId, !isCurrentlySaved)
        }
    }

    // Update highlights/annotations
    fun saveAnnotations(newsId: String, note: String?) {
        viewModelScope.launch {
            repository.updateAnnotations(newsId, note)
        }
    }

    // Update tags
    fun updateArticleTags(newsId: String, tags: String) {
        viewModelScope.launch {
            repository.updateCollectionTags(newsId, tags)
        }
    }

    // Publish New Web3 Cryptographic Signed News
    fun publishCustomNews(
        headline: String,
        body: String,
        category: String,
        publisherId: String,
        priceModel: String,
        priceAmount: Double,
        sources: List<String>,
        parentNewsId: String? = null,
        isCorrection: Boolean = false,
        onPublished: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val articleId = repository.publishNews(
                headline = headline,
                body = body,
                category = category,
                publisherId = publisherId,
                priceModel = priceModel,
                priceAmount = priceAmount,
                sources = sources,
                parentEventId = parentNewsId,
                isCorrection = isCorrection,
                correctedNewsId = if (isCorrection) parentNewsId else null
            )
            onPublished(articleId)
        }
    }

    // Reset Database
    fun fullResetDatabase() {
        viewModelScope.launch {
            repository.clearVaultDatabase()
            refreshWalletState()
        }
    }
}

sealed interface AureliaScreen {
    object Feed : AureliaScreen
    object Vault : AureliaScreen
    object Registry : AureliaScreen // Publishers & credibility logs
    object PublishSuite : AureliaScreen // Create / Correction Publisher form
    object SystemLogs : AureliaScreen // P2P network diagnostics & P2P mesh log console
    object ArticleDetail : AureliaScreen
}

class AureliaViewModelFactory(private val repository: AureliaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AureliaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AureliaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
