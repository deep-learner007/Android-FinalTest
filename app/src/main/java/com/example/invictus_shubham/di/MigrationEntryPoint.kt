package com.example.invictus_shubham.di

import com.example.invictus_shubham.data.local.AppDatabase
import com.example.invictus_shubham.data.local.SecureSessionManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MigrationEntryPoint {
    fun database(): AppDatabase
    fun sessionManager(): SecureSessionManager
}
