package com.example.newsapp.domain.usecase.article

import com.example.newsapp.domain.repository.NewsRepository
import javax.inject.Inject

class UpdateArticlesForAllSubscriptionsUseCase @Inject constructor(
    private val newsRepository: NewsRepository
) {
    suspend operator fun invoke() : List<String> {
      return  newsRepository.updateArticlesForAllSubscriptions()
    }
}
