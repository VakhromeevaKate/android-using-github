package com.example.githubauthorize

data class GitHubUser(
    val login: String,
    val name: String?,
    val avatar_url: String,
    val bio: String?,
    val public_repos: Int,
    val followers: Int,
    val following: Int
)