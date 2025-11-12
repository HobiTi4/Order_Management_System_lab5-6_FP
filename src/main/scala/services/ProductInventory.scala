package services

import scala.collection.mutable
import scala.concurrent.{Future, ExecutionContext}
import scala.concurrent.ExecutionContext.Implicits.global

import models.{Order, OrderItem, Pending}

object ProductInventory {
  val stock: mutable.Map[String, Int] = mutable.Map(
    "p1" -> 1
  )

  def resetStock(): Unit = {
    println(s"\nSYSTEM: Resetting stock... 'p1' is now 1")
    stock("p1") = 1
  }

  def unsafePurchase(clientId: String, productId: String, quantity: Int): Future[Either[String, Order]] = Future {
    val available = stock.getOrElse(productId, 0)

    if (available >= quantity) {
      println(s"Thread ${Thread.currentThread().getName}: (Unsafe) Stock check OK. Going to sleep...")
      Thread.sleep(150)

      stock(productId) = available - quantity
      println(s"Thread ${Thread.currentThread().getName}: (Unsafe) Woke up. Stock set to ${stock(productId)}. Sold!")
      val item = OrderItem(productId, quantity, BigDecimal(0))
      Right(Order(java.util.UUID.randomUUID().toString, clientId, List(item), Pending))
    }else {
      println(s"Thread ${Thread.currentThread().getName}: (Unsafe) Not enough stock.")
      Left(s"Not enough stock for $productId")
    }
  }.recover {
    case e: Exception => Left(s"Unexpected error: ${e.getMessage}")
  }

  def safePurchase(clientId: String, productId: String, quantity: Int): Future[Either[String, Order]] = Future {
    stock.synchronized {

      val available = stock.getOrElse(productId, 0)

      if (available >= quantity) {
        println(s"Thread ${Thread.currentThread().getName}: (Safe) Stock check OK. Applying change...")

        Thread.sleep(150)

        stock(productId) = available - quantity
        println(s"Thread ${Thread.currentThread().getName}: (Safe) Change applied. Stock: ${stock(productId)}. Sold!")

        val item = OrderItem(productId, quantity, BigDecimal(0))
        Right(Order(java.util.UUID.randomUUID().toString, clientId, List(item), Pending))
      } else {
        println(s"Thread ${Thread.currentThread().getName}: (Safe) Not enough stock.")
        Left(s"Not enough stock for $productId")
      }
    }
  }.recover {
    case e: Exception =>
      Left(s"Unexpected error: ${e.getMessage}")
  }
}
