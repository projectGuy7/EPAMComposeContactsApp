package com.example.epamcomposecontactslist.di

import com.example.epamcomposecontactslist.data.RepositoryImpl
import com.example.epamcomposecontactslist.domain.Repository
import com.example.epamcomposecontactslist.presentation.ContactsViewModel
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

val appModule = module {
    single<RepositoryImpl>() bind Repository::class
    viewModel<ContactsViewModel>()
}