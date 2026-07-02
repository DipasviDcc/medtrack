package com.zouzixuan.s35799064.medtrack

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zouzixuan.s35799064.medtrack.ui.screen.ClinicianDashboardScreen
import com.zouzixuan.s35799064.medtrack.viewmodel.MedCoachViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.MedCoachViewModelFactory
import com.zouzixuan.s35799064.medtrack.ui.screen.ClaimAccountScreen
import com.zouzixuan.s35799064.medtrack.ui.navigation.BottomNavBar
import com.zouzixuan.s35799064.medtrack.ui.navigation.Routes
import com.zouzixuan.s35799064.medtrack.ui.screen.AddMedicationScreen
import com.zouzixuan.s35799064.medtrack.ui.screen.ClinicianLoginScreen
import com.zouzixuan.s35799064.medtrack.ui.screen.HomeScreen
import com.zouzixuan.s35799064.medtrack.ui.screen.LoginScreen
import com.zouzixuan.s35799064.medtrack.ui.screen.MedCoachScreen
import com.zouzixuan.s35799064.medtrack.ui.screen.SettingsScreen
import com.zouzixuan.s35799064.medtrack.ui.screen.SymptomTrendScreen
import com.zouzixuan.s35799064.medtrack.ui.screen.SymptomsScreen
import com.zouzixuan.s35799064.medtrack.viewmodel.AddMedicationViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.AddMedicationViewModelFactory
import com.zouzixuan.s35799064.medtrack.viewmodel.ClaimAccountViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.ClaimAccountViewModelFactory
import com.zouzixuan.s35799064.medtrack.viewmodel.ClinicianViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.ClinicianViewModelFactory
import com.zouzixuan.s35799064.medtrack.viewmodel.HomeViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.HomeViewModelFactory
import com.zouzixuan.s35799064.medtrack.viewmodel.LoginViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.LoginViewModelFactory
import com.zouzixuan.s35799064.medtrack.viewmodel.SettingsViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.SettingsViewModelFactory
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomTrendViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomTrendViewModelFactory
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomsViewModel
import com.zouzixuan.s35799064.medtrack.viewmodel.SymptomsViewModelFactory

@Composable
fun MedTrackApp(
    appContainer: MedTrackAppContainer
) {
    val navController = rememberNavController()

    val startDestination = if (appContainer.sessionManager.isLoggedIn()) {
        Routes.HOME
    } else {
        Routes.LOGIN
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomBarRoutes = setOf(
        Routes.HOME,
        Routes.SYMPTOMS,
        Routes.MEDCOACH,
        Routes.SETTINGS
    )

    val shouldShowBottomBar = currentDestination?.route in bottomBarRoutes

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar) {
                BottomNavBar(
                    navController = navController,
                    currentDestination = currentDestination
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Routes.LOGIN) {
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModelFactory(
                        patientRepository = appContainer.patientRepository,
                        sessionManager = appContainer.sessionManager
                    )
                )

                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    },
                    onClaimAccountClick = {
                        navController.navigate(Routes.CLAIM_ACCOUNT)
                    }
                )
            }

            composable(Routes.CLAIM_ACCOUNT) {
                val claimAccountViewModel: ClaimAccountViewModel = viewModel(
                    factory = ClaimAccountViewModelFactory(
                        patientRepository = appContainer.patientRepository
                    )
                )

                ClaimAccountScreen(
                    viewModel = claimAccountViewModel,
                    onClaimSuccess = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.CLAIM_ACCOUNT) {
                                inclusive = true
                            }
                        }
                    },
                    onBackToLoginClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.HOME) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModelFactory(
                        patientRepository = appContainer.patientRepository,
                        medicationRepository = appContainer.medicationRepository,
                        takenStatusRepository = appContainer.takenStatusRepository,
                        sessionManager = appContainer.sessionManager
                    )
                )

                HomeScreen(
                    viewModel = homeViewModel,
                    onAddMedicationClick = {
                        navController.navigate(Routes.ADD_MEDICATION)
                    }
                )
            }

            composable(Routes.SYMPTOMS) {
                val symptomsViewModel: SymptomsViewModel = viewModel(
                    factory = SymptomsViewModelFactory(
                        symptomRepository = appContainer.symptomRepository,
                        sessionManager = appContainer.sessionManager
                    )
                )

                SymptomsScreen(
                    viewModel = symptomsViewModel,
                    onViewTrendsClick = {
                        navController.navigate(Routes.SYMPTOM_TRENDS)
                    }
                )
            }
            composable(Routes.SYMPTOM_TRENDS) {
                val symptomTrendViewModel: SymptomTrendViewModel = viewModel(
                    factory = SymptomTrendViewModelFactory(
                        symptomRepository = appContainer.symptomRepository,
                        sessionManager = appContainer.sessionManager
                    )
                )

                SymptomTrendScreen(
                    viewModel = symptomTrendViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.MEDCOACH) {
                val medCoachViewModel: MedCoachViewModel = viewModel(
                    factory = MedCoachViewModelFactory(
                        medicationRepository = appContainer.medicationRepository,
                        symptomRepository = appContainer.symptomRepository,
                        medCoachRepository = appContainer.medCoachRepository,
                        sessionManager = appContainer.sessionManager
                    )
                )

                MedCoachScreen(
                    viewModel = medCoachViewModel
                )
            }

            composable(Routes.SETTINGS) {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModelFactory(
                        patientRepository = appContainer.patientRepository,
                        sessionManager = appContainer.sessionManager
                    )
                )

                SettingsScreen(
                    viewModel = settingsViewModel,
                    onLogoutSuccess = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onClinicianLoginClick = {
                        navController.navigate(Routes.CLINICIAN_LOGIN)
                    }
                )
            }

            composable(Routes.CLINICIAN_LOGIN) {
                val clinicianViewModel: ClinicianViewModel = viewModel(
                    factory = ClinicianViewModelFactory(
                        clinicianRepository = appContainer.clinicianRepository
                    )
                )

                ClinicianLoginScreen(
                    viewModel = clinicianViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onLoginSuccess = {
                        navController.navigate(Routes.CLINICIAN_DASHBOARD)
                    }
                )
            }
            composable(Routes.CLINICIAN_DASHBOARD) {
                val clinicianViewModel: ClinicianViewModel = viewModel(
                    factory = ClinicianViewModelFactory(
                        clinicianRepository = appContainer.clinicianRepository
                    )
                )

                ClinicianDashboardScreen(
                    viewModel = clinicianViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.ADD_MEDICATION) {
                val addMedicationViewModel: AddMedicationViewModel = viewModel(
                    factory = AddMedicationViewModelFactory(
                        medicationRepository = appContainer.medicationRepository,
                        sessionManager = appContainer.sessionManager
                    )
                )

                AddMedicationScreen(
                    viewModel = addMedicationViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onSaveSuccess = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}