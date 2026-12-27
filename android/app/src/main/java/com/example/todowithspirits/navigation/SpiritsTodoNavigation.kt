package com.example.todowithspirits.navigation

import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.core.auth.SessionExpiredNotifier
import com.example.todowithspirits.feature.add.AddRoute
import com.example.todowithspirits.feature.add.viewmodel.ADD_DATE_ARG
import com.example.todowithspirits.feature.alarm.AlarmRoute
import com.example.todowithspirits.feature.bestiary.BestiaryRoute
import com.example.todowithspirits.feature.findpw.FindPasswordRoute
import com.example.todowithspirits.feature.setting.main.WithdrawScreen
import com.example.todowithspirits.feature.setting.data.DataSettingRoute
import com.example.todowithspirits.feature.setting.display.DisplaySettingRoute
import com.example.todowithspirits.feature.setting.alarm.AlarmSettingRoute
import com.example.todowithspirits.feature.calendar.CalendarRoute
import com.example.todowithspirits.feature.search.SearchRoute
import com.example.todowithspirits.feature.search.viewmodel.SEARCH_QUERY_ARG
import com.example.todowithspirits.feature.setting.changepw.ChangePasswordRoute
import com.example.todowithspirits.feature.setting.editprofile.EditProfileRoute
import com.example.todowithspirits.feature.login.EmailLoginRoute
import com.example.todowithspirits.feature.login.LoginRoute
import com.example.todowithspirits.feature.onboarding.OnboardingRoute
import com.example.todowithspirits.feature.signup.SignUpScreen
import com.example.todowithspirits.feature.splash.SplashScreen
import com.example.todowithspirits.feature.splash.viewmodel.SplashDestination
import com.example.todowithspirits.feature.starter.StarterSpiritRoute
import com.example.todowithspirits.feature.home.HomeRoute
import com.example.todowithspirits.feature.wardrobe.WardrobeRoute
import com.example.todowithspirits.feature.setting.main.MainSettingRoute
import com.example.todowithspirits.util.ToastUtil
import java.time.LocalDate

@Composable
fun SpiritsTodoNavigation(
    navController: NavHostController,
    modifier: Modifier
) {
    val navigateToAddOnDate: (LocalDate) -> Unit = { date ->
        navController.navigate("${Screen.Add.route}?$ADD_DATE_ARG=$date")
    }
    val navigateToEditTask: (Long) -> Unit = { taskId ->
        navController.navigate("${Screen.Add.route}?taskId=$taskId")
    }
    val navigateToAlarm: () -> Unit = { navController.navigate(Screen.Alarm.route) }
    val navigateToAlarmSetting: () -> Unit = { navController.navigate(Screen.AlarmSetting.route) }
    val navigateToWithdraw: () -> Unit = { navController.navigate(Screen.Withdraw.route) }
    val navigateToDisplaySetting: () -> Unit = { navController.navigate(Screen.DisplaySetting.route) }
    val navigateToDataSetting: () -> Unit = { navController.navigate(Screen.DataSetting.route) }
    val navigateToNicknameEdit: () -> Unit = { navController.navigate(Screen.EditProfile.route) }
    val navigateToChangePassword: () -> Unit = { navController.navigate(Screen.ChangePassword.route) }
    val navigateToLogout: () -> Unit = {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }
    val navigateToHome: () -> Unit = {
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    // 홈에서 다른 화면으로 갈 때: 홈을 백스택에 남기고 상태를 저장/복원한다.
    val navigateFromHome: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Screen.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val onBack: () -> Unit = { navController.popBackStack() }
    // 대표 정령이 없는 계정(가입 직후 등): 로그인/회원가입 화면을 백스택에서 지우고 첫 정령 선택으로 간다.
    val navigateToStarterSpirit: () -> Unit = {
        navController.navigate(Screen.StarterSpirit.route) {
            popUpTo(Screen.Login.route) { inclusive = true }
        }
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        SessionExpiredNotifier.events.collect {
            ToastUtil.show(context, "세션이 만료되었습니다. 다시 로그인해주세요")
            navigateToLogout()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = { splashDestination ->
                    val destination = when (splashDestination) {
                        SplashDestination.ONBOARDING -> Screen.Onboarding.route
                        SplashDestination.LOGIN -> Screen.Login.route
                        SplashDestination.STARTER_SPIRIT -> Screen.StarterSpirit.route
                        SplashDestination.HOME -> Screen.Home.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingRoute(
                navigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginRoute(
                navigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                navigateToStarterSpirit = navigateToStarterSpirit,
                navigateToEmailLogin = { navController.navigate(Screen.EmailLogin.route) },
                navigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }

        composable(Screen.EmailLogin.route) {
            EmailLoginRoute(
                navigateBack = onBack,
                navigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                navigateToStarterSpirit = navigateToStarterSpirit,
                navigateToFindPassword = { navController.navigate(Screen.FindPassword.route) }
            )
        }

        composable(Screen.FindPassword.route) {
            FindPasswordRoute(navigateBack = onBack)
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onBack = onBack,
                onSignUpSuccess = navigateToStarterSpirit
            )
        }

        composable(Screen.StarterSpirit.route) {
            StarterSpiritRoute(
                navigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.StarterSpirit.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeRoute(
                navigateToAlarm = navigateToAlarm,
                navigateToMyPage = { navigateFromHome(Screen.MainSetting.route) },
                navigateToBestiary = { navigateFromHome(Screen.Bestiary.route) },
                navigateToCalendar = { navigateFromHome(Screen.Calendar.route) },
                navigateToAdd = { navigateFromHome(Screen.Add.route) },
                navigateToWardrobe = { navigateFromHome(Screen.Wardrobe.route) },
                navigateToEditTask = navigateToEditTask
            )
        }

        composable(Screen.Calendar.route) {
            CalendarRoute(
                navigateToAdd = navigateToAddOnDate,
                navigateToEditTask = navigateToEditTask,
                navigateBack = onBack,
                navigateToSearch = { query ->
                    navController.navigate("${Screen.Search.route}?$SEARCH_QUERY_ARG=${Uri.encode(query)}")
                }
            )
        }

        composable(
            route = "${Screen.Search.route}?$SEARCH_QUERY_ARG={$SEARCH_QUERY_ARG}",
            arguments = listOf(navArgument(SEARCH_QUERY_ARG) { type = NavType.StringType; defaultValue = "" })
        ) {
            SearchRoute(navigateBack = onBack, navigateToEditTask = navigateToEditTask)
        }

        composable(Screen.Bestiary.route) {
            BestiaryRoute(navigateBack = onBack)
        }

        composable(Screen.Wardrobe.route) {
            WardrobeRoute(navigateBack = onBack)
        }

        composable(
            route = "${Screen.Add.route}?taskId={taskId}&$ADD_DATE_ARG={$ADD_DATE_ARG}",
            arguments = listOf(
                navArgument("taskId") { type = NavType.LongType; defaultValue = -1L },
                navArgument(ADD_DATE_ARG) { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId")?.takeIf { it != -1L }

            AddRoute(taskId = taskId, navigateBack = onBack)
        }

        composable(Screen.Alarm.route) {
            AlarmRoute(
                navigateBack = onBack,
                navigateToSetting = navigateToAlarmSetting
            )
        }

        composable(Screen.AlarmSetting.route) {
            AlarmSettingRoute(navigateBack = onBack)
        }

        composable(Screen.MainSetting.route) {
            MainSettingRoute(
                navigateBack = navigateToHome,
                navigateToEditProfile = navigateToNicknameEdit,
                navigateToAlarmSetting = navigateToAlarmSetting,
                navigateToDisplaySetting = navigateToDisplaySetting,
                navigateToDataSetting = navigateToDataSetting,
                navigateToChangePassword = navigateToChangePassword,
                navigateToWithdraw = navigateToWithdraw,
                navigateToLogin = navigateToLogout
            )
        }

        composable(Screen.Withdraw.route) {
            WithdrawScreen(
                onBack = onBack,
                onWithdrawSuccess = navigateToLogout
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileRoute(navigateBack = onBack)
        }

        composable(Screen.ChangePassword.route) {
            ChangePasswordRoute(navigateBack = onBack)
        }

        composable(Screen.DisplaySetting.route) {
            DisplaySettingRoute(navigateBack = onBack)
        }

        composable(Screen.DataSetting.route) {
            DataSettingRoute(navigateBack = onBack)
        }
    }
}
