package com.example.todowithspirits.navigation

sealed class Screen(val route: String) {
    data object Splash: Screen("splash")
    data object Login: Screen("login")
    data object EmailLogin: Screen("emailLogin")
    data object SignUp: Screen("signUp")
    data object FindPassword: Screen("findPassword")
    data object StarterSpirit: Screen("starterSpirit")
    data object Home: Screen("home")
    data object Calendar: Screen("calendar")
    data object Search: Screen("search")
    data object Bestiary: Screen("bestiary")
    data object Wardrobe: Screen("wardrobe")
    data object Add: Screen("add")
    data object Alarm: Screen("alarm")
    data object AlarmSetting: Screen("alarmSetting")
    data object MainSetting: Screen("mainSetting")
    data object Withdraw: Screen("withdraw")
    data object EditProfile: Screen("editProfile")
    data object ChangePassword: Screen("changePassword")
    data object DisplaySetting: Screen("displaySetting")
    data object DataSetting: Screen("dataSetting")
}