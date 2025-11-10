package services

import models._
import java.util.UUID

object StoreUtils {
  def findById[T <: Identifiable](list: List[T], targetId: String): Option[T] = {
    list.find(_.id == targetId)
  }

  def filterByCategory(list: List[Product], categoryId: String): List[Product] =
    list.filter(_.category.id == categoryId)

  def totalRevenue(orders: List[Order]): BigDecimal =
    orders.foldLeft(BigDecimal(0))(_ + _.totalOrderCost)

  type OrderResult = (Store, Order)

  def placeOrder(store: Store, clientId: String, itemsRequests: Map[String, Int]): Either[String, OrderResult] = {
    for {
      client <- findById(store.clients, clientId).toRight(s"client ${clientId} not found!")
      orderItems <- validateAndBuildItems(store.products, itemsRequests)
      totalCost = orderItems.map(_.totalCost).sum
      _ <- if(client.balance >= totalCost) Right(true)
      else Left(s"Insufficient funds. Required: $totalCost, Available: ${client.balance}")
    } yield{
      val newOrderId = UUID.randomUUID().toString
      val newOrder = Order(newOrderId, client.id, orderItems, Pending)
      val updatedClient = client.copy(balance = client.balance - totalCost)
      val updatedStore = store.updateClient(updatedClient).addOrder(newOrder)

      (updatedStore, newOrder)
    }
  }
  def validateAndBuildItems(products: List[Product], requests: Map[String, Int]): Either[String, List[OrderItem]] = {
    requests.foldLeft[Either[String, List[OrderItem]]](Right(List.empty)){
      case (Right(accItems), (productId, quantity)) =>
        findById(products, productId) match {
          case Some(product) => Right(OrderItem(productId, quantity, product.price) :: accItems)
          case None => Left(s"Product $productId not found")
        }
      case (left @ Left(_), _) => left
    }
  }
}
