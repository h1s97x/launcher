package com.zenkit.launcher.domain

const val MAX_FOLDER_NAME_LENGTH = 20
const val MAX_FOLDER_APPS = 20
const val DEFAULT_FOLDER_NAME = "文件夹"

/** 桌面应用文件夹：按顺序收纳若干应用包名（同一应用最多属于一个文件夹）。 */
data class AppFolder(
    val id: String,
    val name: String,
    val packages: List<String> = emptyList(),
)
