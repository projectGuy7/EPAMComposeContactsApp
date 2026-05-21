package com.example.epamcomposecontactslist.di

import com.example.epamcomposecontactslist.data.RepositoryImpl
import com.example.epamcomposecontactslist.domain.Repository
import com.example.epamcomposecontactslist.presentation.ContactsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {
    single<RepositoryImpl>{
        RepositoryImpl(androidContext())
    } bind Repository::class
    viewModel<ContactsViewModel> {
        ContactsViewModel(get())
    }
}