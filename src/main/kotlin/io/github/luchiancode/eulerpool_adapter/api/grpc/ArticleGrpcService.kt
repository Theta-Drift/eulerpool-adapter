package io.github.luchiancode.eulerpool_adapter.api.grpc

import com.google.protobuf.Timestamp
import io.github.luchiancode.eulerpool_adapter.service.article.ArticleService
import io.github.luchiancode.eulerpool.grpc.Article
import io.github.luchiancode.eulerpool.grpc.ArticleServiceGrpc
import io.github.luchiancode.eulerpool.grpc.LatestArticlesRequest
import io.github.luchiancode.eulerpool.grpc.LatestArticlesResponse
import io.grpc.stub.StreamObserver
import org.springframework.stereotype.Service

@Service
internal class ArticleGrpcService(
    private val articleService: ArticleService,
) : ArticleServiceGrpc.ArticleServiceImplBase() {

    override fun getLatestArticles(request: LatestArticlesRequest, responseObserver: StreamObserver<LatestArticlesResponse>) {
        val limit = request.limit.coerceIn(1, 20)
        val articles = articleService.getLatestArticles(limit).map { article ->
            Article.newBuilder()
                .setId(article.id ?: 0L)
                .setTitle(article.title)
                .setDescription(article.description)
                .setLink(article.link ?: "")
                .setCategory(article.category ?: "")
                .setPublishedAt(
                    Timestamp.newBuilder()
                        .setSeconds(article.pubDate.epochSecond)
                        .setNanos(article.pubDate.nano)
                        .build()
                )
                .build()
        }

        responseObserver.onNext(LatestArticlesResponse.newBuilder().addAllArticles(articles).build())
        responseObserver.onCompleted()
    }
}
