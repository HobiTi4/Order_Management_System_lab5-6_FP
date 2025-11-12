package services

import org.scalatest.funsuite.AsyncFunSuite
import models.{Client}
import java.util.NoSuchElementException
import org.scalatest.concurrent.ScalaFutures

class AsyncOrderServiceTest extends AsyncFunSuite with ScalaFutures {

  val testClient = Client("client-123", "Test User", BigDecimal(10000))

  test("placeOrder should successfully create an order with valid data") {

    val cart = Map("p1" -> 1)

    val resultFuture = AsyncOrderService.placeOrder(testClient, cart)

    resultFuture.map { resultEither =>
      assert(resultEither.isRight)
    }
  }
  test("placeOrder should fail the Future if a product ID is not found") {
    val cart = Map("p1" -> 1, "bad-id" -> 1)

    val resultFuture = AsyncOrderService.placeOrder(testClient, cart)
    recoverToSucceededIf[NoSuchElementException] {
      resultFuture
    }
  }
}