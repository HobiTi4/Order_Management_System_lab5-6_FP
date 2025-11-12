package services

import models.{Client, Order, OrderItem, Pending}

import scala.concurrent.{ExecutionContext, Future}
import scala.concurrent.ExecutionContext.Implicits.global
import services.StoreDataService.*

object AsyncOrderService {
  def placeOrder(client: Client, items: Map[String, Int]): Future[Either[String, Order]] = {
    val itemsList = items.toList

    val listOfFutureItems: List[Future[OrderItem]] = itemsList.map{
      case(productId, quantity) =>
        fetchProductPrice(productId).map {price =>
          OrderItem(productId, quantity, price)
        }
    }
    val futureOrderItems: Future[List[OrderItem]] = Future.sequence(listOfFutureItems)

    val resultFuture: Future[Either[String, Order]] = for {
      orderItems <- futureOrderItems
      totalCost = orderItems.map(_.totalCost).sum
      paymentResult <- safeProcessPayment(client, totalCost)
    } yield {
      paymentResult match {
        case Right(transactionId) =>
          println(s"Payment successful! Transaction ID: $transactionId")
          Right(Order(java.util.UUID.randomUUID().toString, client.id, orderItems, Pending))

        case Left(errorMsg) =>
          println(s"Failure! Payment error: $errorMsg")
          Left(errorMsg)
      }
    }
    resultFuture
  }
}
