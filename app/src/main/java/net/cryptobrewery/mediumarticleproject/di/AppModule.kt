package net.cryptobrewery.mediumarticleproject.di

import net.cryptobrewery.mediumarticleproject.data.FileSystem
import net.cryptobrewery.mediumarticleproject.data.ProjectRepository
import net.cryptobrewery.mediumarticleproject.ui.editor.EditorViewModel
import net.cryptobrewery.mediumarticleproject.ui.projects.ProjectsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { FileSystem() }
    single { ProjectRepository(get()) }
    viewModel { ProjectsViewModel(get()) }
    viewModel { EditorViewModel(get()) }
}
