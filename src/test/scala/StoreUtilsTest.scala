package services

import org.scalatest.funsuite.AnyFunSuite
import models._

class StoreUtilsTest extends AnyFunSuite {

  val category = Category("c1", "Books")
  val p1 = Product("p1", "Scala Book", BigDecimal(50), category)
  val p2 = Product("p2", "Java Book", BigDecimal(45), category)

  val richClient = Client("cl1", "Roman", BigDecimal(1000))
  val poorClient = Client("cl2", "Student", BigDecimal(10))

  test("findById returns Some if element exists") {
    val list = List(p1, p2)
    assert(StoreUtils.findById(list, "p1") == Some(p1))
  }

  test("findById returns None if element missing") {
    assert(StoreUtils.findById(List(p1), "p3") == None)
  }

  test("filterByCategory returns correct products") {
    val otherCat = Category("c2", "Food")
    val p3 = Product("p3", "Apple", BigDecimal(1), otherCat)
    val list = List(p1, p2, p3)

    val books = StoreUtils.filterByCategory(list, "c1")
    assert(books.length == 2)
    assert(books.contains(p1))
    assert(books.contains(p2))
    assert(!books.contains(p3))
  }

  test("totalRevenue calculates sum correctly") {
    val o1 = Order("o1", "cl1", List(OrderItem("p1", 2, BigDecimal(50))))
    val o2 = Order("o2", "cl2", List(OrderItem("p2", 1, BigDecimal(45))))

    assert(StoreUtils.totalRevenue(List(o1, o2)) == BigDecimal(145))
  }

  test("validateAndBuildItems returns Right with items if all products exist") {
    val requests = Map("p1" -> 2, "p2" -> 1)
    val products = List(p1, p2)

    val result = StoreUtils.validateAndBuildItems(products, requests)
    assert(result.isRight)
    val items = result.getOrElse(fail("Expected Right with items"))
    assert(items.length == 2)
    assert(items.map(_.totalCost).sum == BigDecimal(145))
  }

  test("validateAndBuildItems returns Left if any product is missing") {
    val requests = Map("p1" -> 1, "GHOST" -> 1)
    val products = List(p1)

    val result = StoreUtils.validateAndBuildItems(products, requests)
    assert(result.isLeft)
    assert(result.left.exists(_.contains("GHOST")))
  }

  test("placeOrder success: creates order and updates client balance") {
    val initialStore = new Store(List(p1, p2), List(richClient), List.empty)
    val requests = Map("p1" -> 2) // Вартість: 2 * 50 = 100

    val result = StoreUtils.placeOrder(initialStore, richClient.id, requests)

    assert(result.isRight)
    val (updatedStore, newOrder) = result.getOrElse(fail("Order should be placed"))

    assert(newOrder.clientId == richClient.id)
    assert(newOrder.status == Pending)
    assert(newOrder.totalOrderCost == BigDecimal(100))

    assert(updatedStore.orders.contains(newOrder))

    val updatedClient = updatedStore.clients.find(_.id == richClient.id).get
    assert(updatedClient.balance == BigDecimal(900))
  }

  test("placeOrder failure: insufficient funds returns Left") {
    val initialStore = new Store(List(p1), List(poorClient), List.empty)
    val requests = Map("p1" -> 1)

    val result = StoreUtils.placeOrder(initialStore, poorClient.id, requests)

    assert(result.isLeft)
    assert(result.left.exists(_.contains("Insufficient funds")))
    assert(initialStore.orders.isEmpty)
  }
}