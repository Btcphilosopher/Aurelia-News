package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.UUID

class AureliaRepository(private val db: AureliaDatabase) {

    private val newsDao = db.newsDao()
    private val vaultDao = db.vaultDao()
    private val logDao = db.logDao()
    private val publisherDao = db.publisherDao()
    private val settingDao = db.settingDao()

    // Expose reactive streams
    val allNews: Flow<List<NewsEntity>> = newsDao.getAllNews()
    val allVaultEntries: Flow<List<VaultEntity>> = vaultDao.getAllVaultEntries()
    val allLogs: Flow<List<AccessLogEntity>> = logDao.getAllLogs()
    val allPublishers: Flow<List<PublisherEntity>> = publisherDao.getAllPublishers()

    // --- INITIALIZE & PRE-SEED DATA ---

    suspend fun initializeDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        // Check if balance or news exists, if not, seed data
        val currentBalance = settingDao.getSetting("user_balance")
        if (currentBalance == null) {
            // Seed Balance and Identity
            settingDao.setSetting(SettingEntity("user_balance", "150.00"))
            settingDao.setSetting(SettingEntity("user_p2p_nickname", "SovereignNode_77"))
            settingDao.setSetting(SettingEntity("user_identity_did", "did:aurelia:vault:7f3a9e10d86b"))
            settingDao.setSetting(SettingEntity("user_private_key", "3a9eccb091f0ae812e99d3fa"))
            settingDao.setSetting(SettingEntity("user_public_key", "047f3a9e10d86bc6b9f1d0a283fa716c"))
        }

        val existingNews = newsDao.getAllNews().first()
        if (existingNews.isEmpty()) {
            seedInitialPublishers()
            seedInitialNewsAndVaults()
            logDao.insertLog(
                AccessLogEntity(
                    newsId = "SYSTEM",
                    action = "SYNC",
                    details = "Aurelia Sovereign News API successfully initialized. Native P2P node synchronized with Aurelia Browser Network."
                )
            )
        }
    }

    private suspend fun seedInitialPublishers() {
        val publishers = listOf(
            PublisherEntity(
                publisherId = "pub-reuters-wire",
                name = "Reuters Global Wire",
                accuracyRate = 99.1,
                correctionCount = 2,
                refundRate = 0.5,
                verificationKey = "04f981e28bc01d9f82d091ab...",
                reputationScore = 4.8
            ),
            PublisherEntity(
                publisherId = "pub-bloomberg-intel",
                name = "Bloomberg Terminal Intel",
                accuracyRate = 98.6,
                correctionCount = 5,
                refundRate = 0.8,
                verificationKey = "04a1b2c3d4e5f60718293a4b...",
                reputationScore = 4.9
            ),
            PublisherEntity(
                publisherId = "pub-aura-core",
                name = "Aurelia Protocol Core Devs",
                accuracyRate = 100.0,
                correctionCount = 0,
                refundRate = 0.0,
                verificationKey = "04f11e22d33c44b55a66b77c...",
                reputationScore = 5.0
            ),
            PublisherEntity(
                publisherId = "pub-citizen-zero",
                name = "Sovereign Citizen Journalist",
                accuracyRate = 91.5,
                correctionCount = 12,
                refundRate = 3.4,
                verificationKey = "048899aabbccddeeff001122...",
                reputationScore = 4.1
            )
        )
        for (pub in publishers) {
            publisherDao.insertPublisher(pub)
        }
    }

    private suspend fun seedInitialNewsAndVaults() {
        // High-quality global wire events
        val newsList = listOf(
            NewsEntity(
                newsId = "news-001",
                headline = "LIQUIDITY RUN: Sovereign DEX Pool Suffers 12M AURA Arbitrage Shock",
                summary = "An algorithmic arbitrage loop exploited a minor dynamic-fee latency gap in the Sovereign DEX Pool. Over 12,000,000 AURA was liquidated in 12 seconds. Real-time network correction is underway.",
                body = "A dynamic arbitrage cycle completed 140 parallel micro-transactions within block 12,004,912, utilizing a minor latency discrepancy in the oracle updates of the Sovereign-AMM. Total loss estimated at 12M AURA credits. Core developers have deployed temporary circuit breakers to prevent ripple liquidity drains across bridging layers. Users are advised that offline caching and browser-native peer settlement mechanisms remain fully operational, proving that local-first Web3 ledger state survives centralized ISP outages. No user-held vaults were directly affected, as decentralized identities rely solely on local cryptographic storage keys.",
                category = "FINANCE",
                timestamp = System.currentTimeMillis() - 300000, // 5 mins ago
                publisherId = "pub-bloomberg-intel",
                contentHash = generateHash("LIQUIDITY RUN: Sovereign DEX Pool Suffers 12M AURA Arbitrage Shock"),
                signature = "sig:5aef6911e0dc12b9a10271bf3189a0da1bc1025a770ccd011be771c99fa281cd369",
                sources = "DEX Smart Contract logs, Aurelia Ledger Block 12004912, Dev Room Alpha",
                credibilityScore = 0.98,
                priceModel = "PAY_PER_ARTICLE",
                priceAmount = 1.50,
                accessPolicy = "PAID",
                versionHistory = "v1: Breaking reports; v2: Added block index validation;"
            ),
            NewsEntity(
                newsId = "news-002",
                headline = "REGULATORY INTELLIGENCE: EU Directives Targeting Local Secure Browser Cryptography",
                summary = "A leaked memo from the European Commission outlines plans to mandate hardware-level backup keys for local storage databases, threatening the offline-first sovereign browser networks.",
                body = "Draft documents leaked by citizen journalists indicate a renewed legislative push to outlaw sandboxed database architectures that do not possess master-key diagnostic paths. The proposal would require secure hardware modules in mobile platforms to export private storage snapshots under court-ordered warrants. Cryptography advocates assert this is fully incompatible with true sovereign identity principles utilized by AURELIA VAULT and local-first SQLite architectures. In response, technical committees are draft-signing code patches to decentralize mesh protocols further, assuring that permanent archival streams can be routed dynamically around regional gateways using decentralized BitTorrent swarm cascades.",
                category = "POLITICS",
                timestamp = System.currentTimeMillis() - 1200000, // 20 mins ago
                publisherId = "pub-citizen-zero",
                contentHash = generateHash("REGULATORY INTELLIGENCE: EU Directives Targeting Local Secure Browser Cryptography"),
                signature = "sig:bf32d91012379daddf7bc9e0012bc09ef7191abcc89de000bc112ea012bd41c8872",
                sources = "EU Technical Committee Draft Doc, EFF Advocacy Desk, Sovereign Dev Group",
                credibilityScore = 0.89,
                priceModel = "PAY_PER_ARTICLE",
                priceAmount = 0.80,
                accessPolicy = "PAID",
                versionHistory = "v1: Initial citizen leak;"
            ),
            NewsEntity(
                newsId = "news-003",
                headline = "PROTOCOL SPECS: Aurelia Core Releases Verifiable Fact Graph Engine v2.4",
                summary = "Official release of the narrative graph update. Introduces cryptographic correction chains, allowing editors to append changes without tampering with the original record timeline.",
                body = "The Core Architecture Group has finalized version 2.4 of the Verifiable Fact Graph specification. The core breakthrough is the 'Immutable Amendment Chain' (IAC). Traditional news portals silently edit past articles to manipulate narratives. Under the IAC protocol, when a correction or edit is submitted, the previous article version remains fully readable with its unique content hash, and is cryptographically chained to the Correction Object. The personal news vault automatically fetches updates to local assets via Peer-to-Peer caching, allowing users to play back editorial revisions over time like local database timelines. This prevents retroactive gaslighting and preserves historical records.",
                category = "TECH",
                timestamp = System.currentTimeMillis() - 3600000, // 1 hour ago
                publisherId = "pub-aura-core",
                contentHash = generateHash("PROTOCOL SPECS: Aurelia Core Releases Verifiable Fact Graph Engine v2.4"),
                signature = "sig:da7a29bc01d9f82d091ab10f2c4149fa81a8bba10d86bc6091fa02c8928de9aee19",
                sources = "Aurelia core repository (v2.4-release-specs), Whitepaper Sec 14b",
                credibilityScore = 1.00,
                priceModel = "FREE",
                priceAmount = 0.00,
                accessPolicy = "FREE",
                versionHistory = "v1: Spec release docs;"
            ),
            // Core Correction News Item to showcase Fact Graph Narrative & Correction chains
            NewsEntity(
                newsId = "news-004",
                headline = "CORRECTION: Sovereign DEX Pool Shock Arbitrage Final Analysis",
                summary = "Official correction to previous Dex losses. Forensic analytics show the actual arbitrage pool loss is 8.4M AURA, not 12M. Part of the transaction flow was batched and refunded locally.",
                body = "Following forensic ledger analysis, security auditors discovered that 3.6M AURA credits were automatically processed via the dynamic flash-backstop contract, routing refunded credits straight to the liquidity buffer within 4 blocks. Thus, final net exposure has been corrected down to 8.4M AURA. Under the Fact Graph Engine, this update is cryptographically chained back to the initial Alert (news-001) as a verified corrective narrative, ensuring complete editorial clarity. The credibility score of Bloomberg Intel was temporarily updated in peer nodes to reflect a minor correction margin, maintaining automated trust scoring.",
                category = "FINANCE",
                timestamp = System.currentTimeMillis() - 150000, // 2.5 mins ago (Newest!)
                publisherId = "pub-bloomberg-intel",
                contentHash = generateHash("CORRECTION: Sovereign DEX Pool Shock Arbitrage Final Analysis"),
                signature = "sig:ff3cfcd92931a7bc81001bc2028fa7cf9a0e6bdfac7e00da98bf1a00bc9faebca28b",
                sources = "Auditor Ledger report, AMM Transaction Vault, Core Dev analysis",
                credibilityScore = 0.99,
                priceModel = "FREE",
                priceAmount = 0.00,
                accessPolicy = "FREE",
                versionHistory = "v1: Core verified corrective analysis;",
                parentEventId = "news-001", // Narrative link!
                isCorrection = true,
                correctedNewsId = "news-001" // Highlights the connection
            ),
            NewsEntity(
                newsId = "news-005",
                headline = "NETWORK INFRASTRUCTURE: P2P Mesh Routing Bridges New York Power Substation Offlines",
                summary = "Sovereign news and identity packages successfully self-propagated through local browser networks using Aurelia Link protocols, bypassing the commercial regional cellular blackouts.",
                body = "A major power transformer failure in south Manhattan disconnected commercial internet service to 140,000 users. However, local sovereign networks remained functional utilizing browser-to-browser P2P Bluetooth and Wi-Fi mesh hopping under the Aurelia Link framework. Over 45,000 news articles and secure payments were processed, batched locally, and dynamically distributed. This demonstrates that decentralized news networks powered by home-node routers can completely replace traditional centralized ISP hubs during infrastructure collapses, ensuring high-density info delivery remains robust during civil stresses.",
                category = "TECH",
                timestamp = System.currentTimeMillis() - 18000000, // 5 hours ago
                publisherId = "pub-reuters-wire",
                contentHash = generateHash("NETWORK INFRASTRUCTURE: P2P Mesh Routing Bridges New York Power Substation Offlines"),
                signature = "sig:1c098dfccbc8e72ba71ab9fa0ea99af3290decf492bc7aefbc0082fdb9f31ab28fd3",
                sources = "Aura Link mesh diagnostics, NY Local Mesh group nodes, Ham operator frequency logs",
                credibilityScore = 0.97,
                priceModel = "PAY_PER_ARTICLE",
                priceAmount = 0.20,
                accessPolicy = "PAID",
                versionHistory = "v1: Initial draft; v2: Confirmed mesh routing statistics;"
            )
        )

        newsDao.insertAllNews(newsList)

        // Seed default vaults
        for (news in newsList) {
            val isUnlocked = news.priceAmount == 0.00
            val vault = VaultEntity(
                newsId = news.newsId,
                isUnlocked = isUnlocked,
                isSavedPermanently = false,
                offlineCached = isUnlocked,
                annotations = null,
                collectionTags = if (news.category == "TECH") "Protocol,Technical" else ""
            )
            vaultDao.insertVaultEntry(vault)
        }
    }

    private fun generateHash(text: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(text.toByteArray(Charsets.UTF_8))
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            UUID.randomUUID().toString().replace("-", "")
        }
    }

    // --- MICROPAYMENT IMPLEMENTATION ---

    suspend fun getWalletBalance(): Double = withContext(Dispatchers.IO) {
        val setting = settingDao.getSetting("user_balance")
        setting?.value?.toDoubleOrNull() ?: 100.00
    }

    suspend fun setWalletBalance(balance: Double) = withContext(Dispatchers.IO) {
        settingDao.setSetting(SettingEntity("user_balance", String.format("%.2f", balance)))
    }

    suspend fun getUserIdentity(): Map<String, String> = withContext(Dispatchers.IO) {
        val did = settingDao.getSetting("user_identity_did")?.value ?: "did:aurelia:vault:7f3a9e10d86b"
        val nick = settingDao.getSetting("user_p2p_nickname")?.value ?: "SovereignNode_77"
        val pubKey = settingDao.getSetting("user_public_key")?.value ?: "047f3a..."
        mapOf("did" to did, "nickname" to nick, "publicKey" to pubKey)
    }

    suspend fun updateNickname(nick: String) = withContext(Dispatchers.IO) {
        settingDao.setSetting(SettingEntity("user_p2p_nickname", nick))
    }

    /**
     * Executes pay-per-use content unlock transaction.
     * Deducts balance and updates Vault record.
     */
    suspend fun executePaymentUnlock(newsId: String): Boolean = withContext(Dispatchers.IO) {
        val news = newsDao.getNewsById(newsId) ?: return@withContext false
        val vault = vaultDao.getVaultEntryById(newsId) ?: VaultEntity(newsId = newsId)

        if (vault.isUnlocked) {
            return@withContext true // Already unlocked
        }

        val balance = getWalletBalance()
        if (balance >= news.priceAmount) {
            val newBalance = balance - news.priceAmount
            setWalletBalance(newBalance)

            // Update vault state, toggle unlocked and cache offline
            val updatedVault = vault.copy(
                isUnlocked = true,
                offlineCached = true,
                lastAccessTime = System.currentTimeMillis()
            )
            vaultDao.insertVaultEntry(updatedVault)

            // Log access & financial transaction
            logDao.insertLog(
                AccessLogEntity(
                    newsId = newsId,
                    action = "UNLOCK",
                    details = "Processed micropayment of ${news.priceAmount} AURA. Digital asset unlocked. New Balance: ${String.format("%.2f", newBalance)} AURA."
                )
            )

            // Adjust simulated economic reward for publisher
            val publisher = publisherDao.getPublisherById(news.publisherId)
            if (publisher != null) {
                // In simulated p2p network, creator balance would increase. We log this as creator monetisation.
                logDao.insertLog(
                    AccessLogEntity(
                        newsId = news.newsId,
                        action = "SYNC",
                        details = "Creator Revenue Settlement: credited ${news.priceAmount} AURA to Publisher ${publisher.name} wallet address."
                    )
                )
            }

            return@withContext true
        } else {
            logDao.insertLog(
                AccessLogEntity(
                    newsId = newsId,
                    action = "UNLOCK",
                    details = "Transaction ABORTED: Insufficient balance. Required: ${news.priceAmount} AURA, available: ${balance} AURA."
                )
            )
            return@withContext false
        }
    }

    // --- CREATOR / PUBLISHER ACTIONS ---

    suspend fun publishNews(
        headline: String,
        body: String,
        category: String,
        publisherId: String,
        priceModel: String,
        priceAmount: Double,
        sources: List<String>,
        parentEventId: String? = null,
        isCorrection: Boolean = false,
        correctedNewsId: String? = null
    ): String = withContext(Dispatchers.IO) {
        val newsId = "news-" + UUID.randomUUID().toString().take(6)
        val plainSources = sources.joinToString(",")
        val contentHash = generateHash(headline + body)

        // Mock digital signature using simulated private key
        val signature = "sig:" + generateHash(contentHash + publisherId).take(64)

        val newsItem = NewsEntity(
            newsId = newsId,
            headline = headline,
            body = body,
            summary = if (body.length > 140) body.take(135) + "..." else body,
            category = category,
            timestamp = System.currentTimeMillis(),
            publisherId = publisherId,
            contentHash = contentHash,
            signature = signature,
            sources = plainSources,
            credibilityScore = if (isCorrection) 0.99 else 0.95,
            priceModel = priceModel,
            priceAmount = priceAmount,
            accessPolicy = if (priceAmount > 0.0) "PAID" else "FREE",
            versionHistory = "v1: Signed cryptographic publishing;",
            parentEventId = parentEventId,
            isCorrection = isCorrection,
            correctedNewsId = correctedNewsId
        )

        newsDao.insertNews(newsItem)

        // Create initial vault state for publisher's local browser node (they naturally own it / unlock it)
        vaultDao.insertVaultEntry(
            VaultEntity(
                newsId = newsId,
                isUnlocked = true,
                isSavedPermanently = true,
                offlineCached = true,
                collectionTags = "Self-Published"
            )
        )

        // Log publishing action
        logDao.insertLog(
            AccessLogEntity(
                newsId = newsId,
                action = "SYNC",
                details = "Verifiable item [${newsId.take(8)}] published by $publisherId. Cryptographic proof generated. SHA-256 Hash: ${contentHash.take(16)}... Signature verified."
            )
        )

        return@withContext newsId
    }

    // --- VAULT ACTIONS ---

    suspend fun saveToVaultPermanently(newsId: String, save: Boolean) = withContext(Dispatchers.IO) {
        val vault = vaultDao.getVaultEntryById(newsId) ?: VaultEntity(newsId = newsId)
        val updated = vault.copy(
            isSavedPermanently = save,
            offlineCached = save // Saved means archived offline
        )
        vaultDao.insertVaultEntry(updated)

        logDao.insertLog(
            AccessLogEntity(
                newsId = newsId,
                action = if (save) "SAVE" else "VIEW",
                details = if (save) "Article indexed permanently in sovereign encrypted folder." else "Removed local persistence indexes. Releasing memory caches."
            )
        )
    }

    suspend fun updateAnnotations(newsId: String, note: String?) = withContext(Dispatchers.IO) {
        vaultDao.updateAnnotations(newsId, note)
        logDao.insertLog(
            AccessLogEntity(
                newsId = newsId,
                action = "ANNOTATION",
                details = if (note != null) "Modified active margin highlights & analysis vectors: \"${if(note.length > 25) note.take(22) + "..." else note}\"" else "Cleared local annotation nodes."
            )
        )
    }

    suspend fun updateCollectionTags(newsId: String, tags: String) = withContext(Dispatchers.IO) {
        vaultDao.updateCollectionTags(newsId, tags)
        logDao.insertLog(
            AccessLogEntity(
                newsId = newsId,
                action = "ANNOTATION",
                details = "Indexed article under thematic groups: [$tags]"
            )
        )
    }

    suspend fun clearVaultDatabase() = withContext(Dispatchers.IO) {
        db.clearAllTables()
        initializeDatabaseIfNeeded()
    }
}
