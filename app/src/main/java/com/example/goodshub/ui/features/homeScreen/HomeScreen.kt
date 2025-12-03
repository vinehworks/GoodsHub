package com.example.goodshub.ui.features.homeScreen

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.goodshub.R

@Composable
fun HomeScreen() {
    val viewModel: HomeScreenViewModel = hiltViewModel()
    val state = viewModel.viewState.collectAsState().value
    val lazyListState = rememberLazyListState()
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                viewModel.setIntent(HomeScreenIntent.OnFabClicked(it))
            }
        }
    )
    val products = viewModel.products.collectAsLazyPagingItems()
    val loadingAnimation by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loading_anim))

    Scaffold(modifier = Modifier.fillMaxSize(), content = { innerPadding ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                           innerPadding
                        ), horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SearchEditText(state.searchedText.toString()) {
                        viewModel.setIntent(HomeScreenIntent.OnSearchTextFiledChanged(it))
                    }
                    Spacer(Modifier.height(8.dp))
                    Crossfade(state.isLoading, animationSpec = tween(600)) { loadState ->

                        if (loadState) {
                            Box(Modifier.fillMaxSize()) {
                                LoadingAnimation(Modifier.align(Alignment.Center), loadingAnimation)
                            }
                        } else {
                            if (products.itemCount == 0) {

                                Box(Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(R.drawable.empty_icon),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .align(
                                                Alignment.Center
                                            )
                                            .size(256.dp)
                                    )

                                }

                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize(), state = lazyListState , horizontalAlignment = Alignment.CenterHorizontally
                                ) {

                                    items(products.itemCount) { index ->
                                        products[index]?.let {
                                            ProductItem(
                                                it.name,
                                                quantity = it.count,
                                                code = it.code,
                                                sellingPrice = it.sellingPrice,
                                                purchasePrice = it.purchasePrice ,
                                                columnsNum = state.columnCount ,
                                                rememberedIcons()
                                            )
                                        }

                                    }


                                }
                            }

                        }
                    }
                }

                ImportProgressDialog(state.progress) { }
            }


        }
    }, floatingActionButton = {
        AnimatedVisibility( visible = lazyListState.isScrollingUp()  , enter = expandIn(tween(400)) , exit = shrinkOut(tween(400))) {
          Box(Modifier.padding(vertical = 12.dp , horizontal = 4.dp)){
              ExtendedFloatingActionButton(
                  text = {
                      Text(text = "وارد کردن")
                  },
                  icon = {
                      Icon(
                          painter = painterResource(R.drawable.ic_import),
                          contentDescription = null
                      )
                  },
                  onClick = { launcher.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) })
          }

        }



    })

}

@Composable
fun SearchEditText(searchedText: String, onValueChange: (String) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection.provides(LayoutDirection.Rtl)) {

        TextField(

            onValueChange = onValueChange,
            value = searchedText,
            placeholder = {
                Text(
                    "نام کالا یا سریال آن را جست و جو کنید",
                    fontSize = 16.sp
                )
            },
            trailingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = ""
                )
            },
            modifier = Modifier.padding(top = 12.dp)
                .fillMaxWidth(0.9f)
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHighest,
                    RoundedCornerShape(8.dp)
                )
                .padding(vertical = 2.dp),

            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,

                )
        )
    }
}

@Composable
fun ProductItem(
    name: String,
    quantity: String? = "",
    code: String? = "",
    sellingPrice: String? = "",
    purchasePrice: String? = "",
    columnsNum:Int ,
    rememberedIcons: IconsData
) {

    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .padding(8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            SingleProductDetailRow(rememberedIcons.good, name, "نام کالا")
            Spacer(modifier = Modifier.height(4.dp))
            SingleProductDetailRow(rememberedIcons.number, quantity.toString(), "تعداد")
            Spacer(modifier = Modifier.height(4.dp))
            SingleProductDetailRow(rememberedIcons.code, code.toString(), "سریال کالا")
            Spacer(modifier = Modifier.height(4.dp))
            SingleProductDetailRow(rememberedIcons.price, sellingPrice.toString(), "قیمت فروش")
            if (columnsNum==6){
                Spacer(modifier = Modifier.height(4.dp))
                SingleProductDetailRow(rememberedIcons.price, purchasePrice.toString(), "قیمت خرید")
            }
        }
    }

}

@Composable
fun SingleProductDetailRow(icon: Painter, text: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(modifier = Modifier.size(24.dp), painter = icon, contentDescription = null)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = " $title : $text", style = MaterialTheme.typography.titleMedium)
    }

}

@Composable
fun rememberedIcons(): IconsData {
    val good = painterResource(R.drawable.ic_good)
    val number = painterResource(R.drawable.ic_number)
    val code = painterResource(R.drawable.ic_code)
    val price = painterResource(R.drawable.ic_price)
    return remember { IconsData(good, number, code, price) }
}


@Composable
fun ImportProgressDialog(progress: Int, onDismiss: () -> Unit) {
    if (progress in 0..99) {  // فقط وقتی progress بین 1 تا 99 است نمایش داده شود
        Dialog(onDismissRequest = onDismiss) {
            Card(
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                modifier = Modifier
                    .width(200.dp)
                    .height(120.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = " در حال وارد کردن . . . ", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "$progress%", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun LoadingAnimation(modifier: Modifier, composition: LottieComposition?) {
    LottieAnimation(
        composition = composition,
        isPlaying = true,
        iterations = LottieConstants.IterateForever,
        speed = 1f,
        modifier = modifier
            .size(256.dp)

    )
}

@Composable
private fun LazyListState.isScrollingUp(): Boolean {
    var previousIndex by remember(this) { mutableIntStateOf(firstVisibleItemIndex) }
    var previousScrollOffset by remember(this) { mutableIntStateOf(firstVisibleItemScrollOffset) }
    return remember(this) {
        derivedStateOf {
            if (previousIndex != firstVisibleItemIndex) {
                previousIndex > firstVisibleItemIndex
            } else {
                previousScrollOffset >= firstVisibleItemScrollOffset
            }.also {
                previousIndex = firstVisibleItemIndex
                previousScrollOffset = firstVisibleItemScrollOffset
            }
        }
    }.value
}
