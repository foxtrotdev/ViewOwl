package com.pc.viewowl.service

import com.pc.viewowl.core.data.InspectorController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ServiceModule {
    @Binds
    @Singleton
    abstract fun bindInspectorController(impl: AccessibilityInspectorController): InspectorController
}
