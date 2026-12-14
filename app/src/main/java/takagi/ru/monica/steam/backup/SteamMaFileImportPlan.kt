package takagi.ru.monica.steam.backup

import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.SteamAccountRevision
import takagi.ru.monica.steam.importer.SteamMaFilePayload

internal class SteamMaFileImportPlan(
    val additions: List<SteamMaFilePayload>,
    val conflicts: Map<String, SteamMaFilePayload>,
    val skipped: Int,
    private val revisions: Map<String, SteamAccountRevision>
) {
    fun isCurrent(accounts: List<SteamAccount>): Boolean = revisions == accounts.revisionsBySteamId()

    fun accepted(replace: Set<String>): List<SteamMaFilePayload> =
        additions + conflicts.filterKeys { it in replace }.values
}

private fun List<SteamAccount>.revisionsBySteamId() = filterNot { it.isTemporary }.associate {
    it.steamId to SteamAccountRevision(it.id, it.createdAt, it.updatedAt)
}

internal fun SteamMaFileZipImport.preview(accounts: List<SteamAccount>): SteamMaFileImportPlan {
    val saved = accounts.filterNot { it.isTemporary }.groupBy { it.steamId }
    val additions = mutableListOf<SteamMaFilePayload>()
    val conflicts = linkedMapOf<String, SteamMaFilePayload>()
    var skipped = skippedEntries
    for ((id, entries) in payloads.groupBy { it.steamId }) {
        val candidate = entries.singleOrNull()
        val matches = saved[id].orEmpty()
        when {
            candidate == null || id.isBlank() || matches.size > 1 -> skipped += entries.size
            matches.isEmpty() -> additions += candidate
            candidate.dropsCredentials(matches.single()) -> skipped++
            else -> conflicts[id] = candidate
        }
    }
    return SteamMaFileImportPlan(additions, conflicts, skipped, accounts.revisionsBySteamId())
}

private fun SteamMaFilePayload.dropsCredentials(saved: SteamAccount): Boolean =
    (saved.sharedSecret.isNotBlank() && sharedSecret.isBlank()) ||
        (!saved.identitySecret.isNullOrBlank() && identitySecret.isNullOrBlank()) ||
        (!saved.revocationCode.isNullOrBlank() && revocationCode.isNullOrBlank()) ||
        (!saved.tokenGid.isNullOrBlank() && tokenGid.isNullOrBlank()) ||
        (!saved.accessToken.isNullOrBlank() && accessToken.isNullOrBlank()) ||
        (!saved.refreshToken.isNullOrBlank() && refreshToken.isNullOrBlank()) ||
        (!saved.steamLoginSecure.isNullOrBlank() && steamLoginSecure.isNullOrBlank())
