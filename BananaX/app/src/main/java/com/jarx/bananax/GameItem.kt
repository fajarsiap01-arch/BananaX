package com.jarx.bananax

data class GameItem(
    val name: String,
    val pkg: String,
    val iconBytes: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameItem) return false
        return pkg == other.pkg
    }
    override fun hashCode(): Int = pkg.hashCode()
}