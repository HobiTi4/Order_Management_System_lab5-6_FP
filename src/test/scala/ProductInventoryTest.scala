package services

import org.scalatest.funsuite.AsyncFunSuite
import org.scalatest.BeforeAndAfterEach
import scala.concurrent.Future

class ProductInventoryTest extends AsyncFunSuite with BeforeAndAfterEach {

  override def beforeEach(): Unit = {
    ProductInventory.resetStock()
  }

  test("safePurchase should allow only ONE purchase when called in parallel") {
    val parallelAttempts = 5
    val productId = "p1"

    val futures: List[Future[Either[String, models.Order]]] =
      (1 to parallelAttempts).toList.map { i =>
        ProductInventory.safePurchase(s"client_$i", productId, 1)
      }

    val allResultsFuture: Future[List[Either[String, models.Order]]] =
      Future.sequence(futures)

    allResultsFuture.map { results =>
      val successCount = results.count(_.isRight)
      assert(successCount == 1)
      assert(ProductInventory.stock(productId) == 0)
    }
  }

  test("unsafePurchase *might* allow multiple purchases (demonstrating race condition)") {
    val parallelAttempts = 5
    val productId = "p1"

    val futures = (1 to parallelAttempts).toList.map { i =>
      ProductInventory.unsafePurchase(s"client_$i", productId, 1)
    }

    val allResultsFuture = Future.sequence(futures)

    allResultsFuture.map { results =>
      val successCount = results.count(_.isRight)

      println(s"[TEST-INFO] Unsafe test: $successCount successes")
      println(s"[TEST-INFO] Unsafe test: Final stock is ${ProductInventory.stock(productId)}")

      assert(successCount >= 1)
    }
  }
}