import models._
import services._
import scala.concurrent.{Future, ExecutionContext, Await}
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration._

object Main extends App {
  println("--- Lab 6 Demonstration ---")

  println("\n--- DEMO 1: Async Order Coordination ---")
  val client = Client("cl1", "Roman", BigDecimal(5000))
  val cart = Map("p1" -> 1, "p2" -> 2)
  val orderFuture = AsyncOrderService.placeOrder(client, cart)
  println(s"Order request sent. Main thread is NOT blocked and continues...")
  val orderResult = Await.result(orderFuture, 5.seconds)
  println(s"Received async result: $orderResult")

  println("\n--- DEMO 2: Race Condition vs. Synchronization ---")

  val productId = "p1" 
  val parallelAttempts = 5 

  println(s"--- Starting experiment: $parallelAttempts threads trying to buy ONE item ($productId) ---")

  ProductInventory.resetStock() 
  println(s"\n--- Running unsafePurchase ---")

  val unsafeFutures: List[Future[Either[String, Order]]] = (1 to parallelAttempts).toList.map { i =>
    ProductInventory.unsafePurchase(s"client_$i", productId, 1)
  }

  val allUnsafeFutures: Future[List[Either[String, Order]]] = Future.sequence(unsafeFutures)
  
  val unsafeResults = Await.result(allUnsafeFutures, 5.seconds)

  val unsafeSuccessCount = unsafeResults.count(_.isRight) 
  println("\n--- Unsafe Results ---")
  println(s"Successful purchases: $unsafeSuccessCount (Should be 1!)")
  println(s"Final stock: ${ProductInventory.stock} (Should be 0!)")
  if (unsafeSuccessCount > 1) {
    println(">>> CONCLUSION: RACE CONDITION! We sold more items than we had!")
  }

  ProductInventory.resetStock() 
  println(s"\n--- Running safePurchase (synchronized) ---")

  val safeFutures: List[Future[Either[String, Order]]] = (1 to parallelAttempts).toList.map { i =>
    ProductInventory.safePurchase(s"client_$i", productId, 1)
  }

  val allSafeFutures: Future[List[Either[String, Order]]] = Future.sequence(safeFutures)

  val safeResults = Await.result(allSafeFutures, 5.seconds)

  val safeSuccessCount = safeResults.count(_.isRight) 
  println("\n--- Safe Results ---")
  println(s"Successful purchases: $safeSuccessCount (Should be 1!)")
  println(s"Final stock: ${ProductInventory.stock} (Should be 0!)")
  if (safeSuccessCount == 1) {
    println(">>> CONCLUSION: SYNCHRONIZED! Only one thread could buy the item.")
  }
}