package com.moneytracker.app.ui

import com.moneytracker.app.AppContainer

/** The shared [AppContainer], used by ViewModel factories for manual DI. */
fun appContainer(): AppContainer = AppContainer.instance
