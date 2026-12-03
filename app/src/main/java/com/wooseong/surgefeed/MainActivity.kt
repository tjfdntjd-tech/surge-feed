package com.wooseong.surgefeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wooseong.surgefeed.data.SurgeRepository
import com.wooseong.surgefeed.ui.DetailScreen
import com.wooseong.surgefeed.ui.FeedScreen
import com.wooseong.surgefeed.ui.FeedViewModel
import com.wooseong.surgefeed.ui.FeedViewModelFactory
import com.wooseong.surgefeed.ui.SettingsScreen
import com.wooseong.surgefeed.ui.theme.SurgeFeedTheme

/**
 * 앱 진입점. 세 화면을 네비게이션으로 연결한다.
 *
 * - feed: 급등주 카드 피드 (VerticalPager, 점수 높은 순)
 * - detail/{ticker}: 종목 상세 (점수 근거·촉매·경고 전문)
 * - settings: 원격 JSON URL 설정
 *
 * 피드·상세·설정이 하나의 FeedViewModel을 공유해 같은 스냅샷을 본다.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SurgeFeedTheme {
                val context = applicationContext
                val repository = remember { SurgeRepository(context) }
                val viewModel: FeedViewModel = viewModel(
                    factory = FeedViewModelFactory(repository),
                )
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "feed") {
                    composable("feed") {
                        FeedScreen(
                            viewModel = viewModel,
                            onCardClick = { ticker ->
                                navController.navigate("detail/$ticker")
                            },
                            onSettingsClick = { navController.navigate("settings") },
                        )
                    }
                    composable(
                        route = "detail/{ticker}",
                        arguments = listOf(navArgument("ticker") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val ticker = backStackEntry.arguments?.getString("ticker").orEmpty()
                        DetailScreen(
                            item = viewModel.findTicker(ticker),
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
