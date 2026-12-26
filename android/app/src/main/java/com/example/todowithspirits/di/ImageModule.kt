package com.example.todowithspirits.di

import com.example.todowithspirits.util.CoilSpiritImagePrefetcher
import com.example.todowithspirits.util.SpiritImagePrefetcher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ImageModule {
    @Binds
    abstract fun bindSpiritImagePrefetcher(impl: CoilSpiritImagePrefetcher): SpiritImagePrefetcher
}
