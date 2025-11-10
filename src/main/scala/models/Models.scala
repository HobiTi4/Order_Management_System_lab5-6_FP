package models

trait Identifiable {
  def id: String
}
sealed trait OrderStatus
case object Pending extends OrderStatus
case object Shipped extends OrderStatus
case object Delivered extends OrderStatus

case class Category(id: String, name: String) extends Identifiable;

case class Product(id: String, name: String, price: BigDecimal, category: Category) extends Identifiable;

case class Client(id: String, name: String, balance: BigDecimal) extends Identifiable {
  def this(id: String, name: String) = this(id, name, BigDecimal(0))
}
  
case class OrderItem(productId: String, quantity: Int, priceAtMoment: BigDecimal) {
  def totalCost: BigDecimal = priceAtMoment * quantity
}

case class Order(id: String, clientId: String, items: List[OrderItem], status: OrderStatus = Pending) extends Identifiable {
  def totalOrderCost: BigDecimal = items.foldLeft(BigDecimal(0))((sum, item) => sum + item.totalCost)
}


