package io.github.luchiancode.eulerpool_adapter.api.grpc

import io.github.luchiancode.eulerpool.grpc.AssetClass as GrpcAssetClass
import io.github.luchiancode.eulerpool.grpc.GetInstrumentsRequest
import io.github.luchiancode.eulerpool.grpc.GetInstrumentsResponse
import io.github.luchiancode.eulerpool.grpc.InstrumentServiceGrpc
import io.github.luchiancode.eulerpool_adapter.db.entities.AssetClass as EntityAssetClass
import io.github.luchiancode.eulerpool_adapter.service.FundamentalsService
import io.grpc.stub.StreamObserver
import org.springframework.stereotype.Service

@Service
internal class InstrumentGrpcService(
    private val fundamentalsService: FundamentalsService,
) : InstrumentServiceGrpc.InstrumentServiceImplBase() {

    override fun getInstruments(request: GetInstrumentsRequest, responseObserver: StreamObserver<GetInstrumentsResponse>) {
        val page = request.page.coerceAtLeast(0)
        val size = request.size.coerceIn(1, 250)
        val instrumentsPage = fundamentalsService.getInstruments(page, size)
        val response = GetInstrumentsResponse.newBuilder()
            .setPage(page)
            .setSize(size)
            .setTotal(instrumentsPage.totalElements)
            .addAllInstruments(
                instrumentsPage.content.map { instrument ->
                    io.github.luchiancode.eulerpool.grpc.Instrument.newBuilder()
                        .setAssetClass(
                            when (instrument.assetClass) {
                                EntityAssetClass.EQUITY -> GrpcAssetClass.EQUITY
                                EntityAssetClass.ETF -> GrpcAssetClass.ETF
                            }
                        )
                        .setIdentifier(instrument.identifier)
                        .setIsin(instrument.isin ?: "")
                        .setTicker(instrument.ticker ?: "")
                        .setName(instrument.name ?: "")
                        .setSector(instrument.sector ?: "")
                        .setWkn(instrument.wkn ?: "")
                        .build()
                }
            )
            .build()

        responseObserver.onNext(response)
        responseObserver.onCompleted()
    }
}
