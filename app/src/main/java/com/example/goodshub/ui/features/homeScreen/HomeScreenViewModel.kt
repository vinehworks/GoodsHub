package com.example.goodshub.ui.features.homeScreen

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.goodshub.model.data.Product
import com.example.goodshub.model.repository.ProductRepository
import com.example.goodshub.ui.baseViewModel.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    val repository: ProductRepository,
    val app: Application
) :
    BaseViewModel<HomeScreenIntent, HomeScreenState, HomeScreenEffect>() {
    

    override fun setInitialState(): HomeScreenState = HomeScreenState("")

    override fun handleIntents(intent: HomeScreenIntent) {
        when (intent) {
            is HomeScreenIntent.OnFabClicked -> {
                setState { copy(progress = 0) } // reset after done

                importExcelFile(intent.uri)
            }

            is HomeScreenIntent.OnSearchTextFiledChanged -> {
                setState { copy(intent.searchedText) }
            }
        }
    }
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val products = viewState.map {
        it.searchedText
    }.debounce(200).distinctUntilChanged().flatMapLatest {
        setState{copy(columnCount = repository.getColumnsCount())}
        delay(500)
        repository.getAllProducts(it)
            .onStart { setState { copy(isLoading = false) } } // وقتی اولین emit هنوز نیامده

    }
        .cachedIn(viewModelScope)

    fun importExcelFile(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.clearProductsTable()
                app.contentResolver.openInputStream(uri)?.use { input ->
                    val df = DataFormatter()
                    val workbook = WorkbookFactory.create(input)
                    val sheet = workbook.getSheetAt(0)
                    val totalRows = sheet.lastRowNum
                    val headerRow = sheet.getRow(0)
                    val columnsCount = headerRow?.lastCellNum?.toInt() ?: 0

                    setSetting(columnsCount)

                    val list = mutableListOf<Product>()
                    for ((index, row) in sheet.withIndex()) {
                        if (row.rowNum == 0) continue // رد کردن هدر

                        val cells = (0 until columnsCount).map { i ->
                            df.formatCellValue(row.getCell(i)) ?: ""
                        }

                        val id = cells.getOrNull(0) ?: ""
                        val name = cells.getOrNull(1) ?: ""
                        val serial = cells.getOrNull(2) ?: ""

                        val purchasePrice: String
                        val sellingPrice: String
                        val count: String

                        when (columnsCount) {
                            5 -> {
                                // فایل اول: 5 ستون
                                sellingPrice = cells.getOrNull(3)?.groupedByThree() + " ریال"
                                purchasePrice = ""
                                count = cells.getOrNull(4) ?: ""
                            }

                            6 -> {
                                // فایل دوم: 6 ستون
                                purchasePrice =
                                    cells.getOrNull(3)?.groupedByThree() + " ریال" // ستون فروش
                                sellingPrice =
                                    cells.getOrNull(4)?.groupedByThree() + " ریال" // ستون فروش
                                count = cells.getOrNull(5) ?: "" // ستون تعداد
                            }

                            else -> {
                                // حالت پیش‌فرض یا فایل غیر استاندارد
                                sellingPrice = ""
                                purchasePrice = ""
                                count = ""
                            }
                        }

                        list.add(
                            Product(
                                name = name,
                                code = serial,
                                count = count,
                                sellingPrice = sellingPrice,
                                purchasePrice = purchasePrice,
                                id = id
                            )
                        )
                        val progressPercent = ((index + 1) * 100 / totalRows)
                        setState { copy(progress = progressPercent) }
                    }

                    repository.insertAllProducts(list)
                    setState { copy(progress = -1 , columnCount = columnsCount)  } // reset after done
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setSetting(columnsCount: Int) {
        repository.setColumnsCount(columnsCount)
        setState { copy(columnCount = columnsCount) }
    }

    fun String.groupedByThree(separator: Char = ','): String {
        // از انتهای رشته شروع می‌کنیم چون فرمت عددی معمولا از سمت راست جدا میشه
        return this.reversed()
            .chunked(3)
            .joinToString(separator.toString())
            .reversed()
    }

}