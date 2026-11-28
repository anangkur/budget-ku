package com.anangkur.budgetku.presentation.features.news

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.ViewModel
import com.anangkur.budgetku.domain.impl.ArticlesSource
import com.anangkur.budgetku.domain.model.news.Article
import com.anangkur.budgetku.presentation.mapper.news.ArticleMapper
import com.anangkur.budgetku.presentation.mapper.BaseResultMapper
import com.anangkur.budgetku.presentation.model.news.ArticleView

class NewsViewModel (
    private val articlesSource: ArticlesSource
): ViewModel(){

    private val mapper = ArticleMapper.getInstance()
    private val baseResultMapper = BaseResultMapper.getInstance<List<Article>>()

    var selectedNews: ArticleView? = null
    var originalNewsUrl = ""

    private val triggerTopHeadlineNews = MutableLiveData<Boolean>()
    val topHeadlineNewsLive = triggerTopHeadlineNews.switchMap {
        articlesSource.getTopHeadlinesNews().map { baseResultMapper.mapToView(it) }
    }
    fun getTopHeadlineNews(){
        triggerTopHeadlineNews.postValue(true)
    }

    private val triggerBusinessNews = MutableLiveData<Boolean>()
    val businessNewsLive = triggerTopHeadlineNews.switchMap {
        articlesSource.getBusinessNews().map { baseResultMapper.mapToView(it) }
    }
    fun getBusinessNews() {
        triggerBusinessNews.postValue(true)
    }

    private val triggerTechNews = MutableLiveData<Boolean>()
    val techNewsLive = triggerTechNews.switchMap {
        articlesSource.getTechNews().map { baseResultMapper.mapToView(it) }
    }
    fun getTechNews() {
        triggerTechNews.postValue(true)
    }

    private val triggerSportNews = MutableLiveData<Boolean>()
    val sportNewsLive = triggerSportNews.switchMap {
        articlesSource.getSportNews().map { baseResultMapper.mapToView(it) }
    }
    fun getSportNews() {
        triggerSportNews.postValue(true)
    }

    fun mapToView(data: List<Article>): List<ArticleView> {
        return data.map { mapper.mapToView(it) }
    }

    val firstTopHeadlineLive = MutableLiveData<ArticleView>()
    val topHeadlineLive = MutableLiveData<List<ArticleView>>()
    fun separateMoviesBreaking(listNews: List<ArticleView>?){
        if (!listNews.isNullOrEmpty()){
            val tempListData = ArrayList<ArticleView>()
            for (i in listNews.indices){
                if (i == 0){
                    firstTopHeadlineLive.postValue(listNews[i])
                }else if (i <= 5){
                    tempListData.add(listNews[i])
                }
            }
            topHeadlineLive.postValue(tempListData)
        }
    }
}