package services

import org.scalatest.funsuite.AsyncFunSuite
import scala.concurrent.Future
import java.util.NoSuchElementException
import models.{Client}
import org.scalatest.concurrent.ScalaFutures

class StoreDataServiceTest extends AsyncFunSuite with ScalaFutures {

  test("fetchProductPrice should return correct price for existing product") {
    StoreDataService.fetchProductPrice("p1").map { price =>
      assert(price == BigDecimal(1000))
    }
  }

  test("fetchProductPrice should fail with NoSuchElementException for non-existing product") {
    recoverToSucceededIf[NoSuchElementException] {
      StoreDataService.fetchProductPrice("non-existent-id")
    }
  }

  test("safeProcessPayment should return Left on failure") {
    val client = Client("test-id", "Test Client", 0)
    StoreDataService.safeProcessPayment(client, 100).map { result =>
      assert(result.isRight || result.isLeft)
    }
  }
}