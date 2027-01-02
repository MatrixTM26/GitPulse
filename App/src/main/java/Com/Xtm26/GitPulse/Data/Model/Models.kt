package Com.Xtm26.GitPulse.Data.Model

import Com.Xtm26.GitPulse.Core.Lang

data class Item(val Title: String, val Detail: String, val Time: String, val Target: String, val Lang: String = "", val Avatar: String = "", val Stars: Int = -1, val Forks: Int = 0)

data class Profile(val Name: String, val Login: String, val Bio: String, val Avatar: String, val Stats: List<Pair<String, Int>>)

data class Repo(val Name: String, val Description: String, val Stats: List<Pair<String, Int>>, val Readme: String, val Commits: List<Item>)

data class Node(val Entries: List<Item>, val Content: String, val Sha: String)

data class Insight(val Total: Int, val Weeks: List<Int>, val ByRepo: List<Pair<String, Int>>, val ByCommit: List<Pair<String, Int>>)
