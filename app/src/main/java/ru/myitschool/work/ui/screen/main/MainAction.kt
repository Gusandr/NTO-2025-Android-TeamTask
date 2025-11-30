package ru.myitschool.work.ui.screen.main

sealed interface MainAction {
    data object NavigateToAuth : MainAction
}