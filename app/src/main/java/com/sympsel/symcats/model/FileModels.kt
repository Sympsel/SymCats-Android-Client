package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.FilePurpose

data class UploadedFile(
    val fileId: String,
    val url: String,
    val originalName: String,
    val contentType: String,
    val size: Long
)

data class ImageUploadOptions(
    val purpose: FilePurpose? = null
)
