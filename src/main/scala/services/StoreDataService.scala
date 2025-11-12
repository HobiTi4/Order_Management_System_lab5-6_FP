package services

import models.{Client, Product, Category}
import scala.concurrent.{Future, ExecutionContext}
import scala.util.Random
import scala.concurrent.ExecutionContext.Implicits.global

object StoreDataService {
  private val simulatedDb: List[Product] = List(
    Product("p1", "Laptop", BigDecimal(1000), Category("c1", "Tech")),
    Product("p2", "Mouse", BigDecimal(50), Category("c1", "Tech")),
    Product("p3", "Keyboard", BigDecimal(150), Category("c1", "Tech")),
    Product("p4", "Backpack", BigDecimal(67), Category("c2", "Accessories")),
    Product("p5", "Watches", BigDecimal(800), Category("c2", "Accessories"))
  )

  def fetchProductPrice(productId: String): Future[BigDecimal] = Future {
    println(s"Querying price for $productId...")
    Thread.sleep(300 + Random.nextInt(200))

    StoreUtils.findById(simulatedDb, productId) match {
      case Some(product) =>
        println(s"Found price for $productId: ${product.price}")
        product.price

      case None =>
        println(s"ERROR: Product $productId not found in DB!")
        throw new NoSuchElementException(s"Product $productId not found")
    }
  }
  def processPayment(client: Client, amount: BigDecimal): Future[String] = Future{
    println(s"Sending payment of $amount for ${client.name}...")
    Thread.sleep(500)
    if (Random.nextInt(5) == 0) {
      println(s"ERROR: Payment failed for ${client.name}!")
      throw new RuntimeException("Payment Service Timeout!")
    }

    println(s"Payment successful for ${client.name}.")
    s"TRX_${Random.nextInt(10000)}"
  }

  def safeProcessPayment(client: Client, amount: BigDecimal) : Future[Either[String, String]] = {
    processPayment(client, amount)
      .map { transactionId =>
        Right(transactionId)
      }
      .recover {
        case e: Exception =>
          println(s"Warning: Payment for ${client.name} failed: ${e.getMessage}")
          Left(e.getMessage)
      }
  }
}
