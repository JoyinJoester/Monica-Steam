package takagi.ru.monica.steam.data

internal fun filterSteamAccounts(
    accounts: List<SteamAccount>,
    query: String
): List<SteamAccount> {
    val normalizedQuery = query.trim()
    if (normalizedQuery.isEmpty()) return accounts
    return accounts.filter { account ->
        account.accountName.contains(normalizedQuery, ignoreCase = true) ||
            account.displayName.contains(normalizedQuery, ignoreCase = true) ||
            account.steamId.contains(normalizedQuery, ignoreCase = true) ||
            account.groupName.orEmpty().contains(normalizedQuery, ignoreCase = true) ||
            account.tags.any { it.contains(normalizedQuery, ignoreCase = true) } ||
            account.note.contains(normalizedQuery, ignoreCase = true)
    }
}

internal fun sortSteamAccountsForDisplay(accounts: List<SteamAccount>): List<SteamAccount> {
    return accounts.sortedWith(
        compareByDescending<SteamAccount> { it.pinned }
            .thenBy { it.sortOrder }
            .thenBy { it.id }
    )
}
