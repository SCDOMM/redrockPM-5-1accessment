package com.example.xiwangnotepad.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.xiwangnotepad.repository.data.CardModel
import com.example.xiwangnotepad.utils.CardDao
import com.example.xiwangnotepad.utils.DataBaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**   
 * 包名称： com.example.xiwangnotepad.viewmodel
 * 类名称：HomeViewModel
 * 类描述：TODO
 * 创建人：韦西波
 * 创建时间：2026-05-03 16:45
 *
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private var _liveData = MutableLiveData<HomeState>()
    val liveData: LiveData<HomeState> get() = _liveData
    private lateinit var dataList: ArrayList<CardModel>
    private var cardDao: CardDao = DataBaseClient.getDataBase(application).cardDao()
    var animCount: Int = 0

    init {
        viewModelScope.launch {
//          addInstance()
            dataList = cardDao.getAllCards() as ArrayList<CardModel>
            _liveData.value = HomeState.NormalState(dataList)
        }
    }

    fun refreshLiveData() {
        viewModelScope.launch {
            dataList = cardDao.getAllCards() as ArrayList<CardModel>
            _liveData.value = HomeState.NormalState(dataList)
        }
    }

    fun moveItem(newOrderList: ArrayList<CardModel>) {
        viewModelScope.launch(Dispatchers.IO) {
            newOrderList.forEachIndexed { index, card ->
                cardDao.updateSortOrder(card.id, index)
            }
        }
    }

    fun removeItem(id: Int) {
        val found = dataList.find { it.id == id }
        if (found != null && dataList.contains(found)) {
            viewModelScope.launch {
                cardDao.deleteCard(found)
            }
            _liveData.value = HomeState.DeleteState(dataList, id)
        }
    }

    fun incrementAnimCount() {
        animCount++
    }

    fun decrementAnimCount() {
        animCount--
    }


    fun addInstance() {
        viewModelScope.launch {
            for (i in 1..50) {
                cardDao.insertCard(CardModel(0, i, (1919810 + i).toString(), 1715286345000, ""))
            }
        }
    }
}

sealed class HomeState {
    data class NormalState(val dataList: ArrayList<CardModel>?) : HomeState()

//    data class RefreshState(val dataList: ArrayList<CardModel>?, val id: Int) : HomeState()
    data class DeleteState(val dataList: ArrayList<CardModel>?, val id: Int) : HomeState()
}