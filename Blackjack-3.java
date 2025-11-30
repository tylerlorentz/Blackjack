import java.util.ArrayList;
import java.util.Stack;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Blackjack {

	/*
	 * The three properties necessary for simulating a game of Blackjack include: 1.
	 * A scanner to prompt input from the user 2. A stack representing a deck of
	 * cards 3. A variable to initialize / track the player's money
	 */
	static Scanner scanner = new Scanner(System.in);
	static Stack<String> deck;
	static int playerMoney;

	// New update
	static int wins = 0;
	static int losses = 0;
	static int draws = 0;

	public static void main(String[] args) {
		// Welcomes the user to the Blackjack table
		System.out.println("Welcome to Blackjack!");

		while (true) {
			// Prompt the user to enter anywhere from 1 to 6 decks of cards
			System.out.println("Enter Number of Decks (1-6):");
			int numDecks = Integer.parseInt(scanner.nextLine());

			// Has the user entered an invalid number of decks?
			// If so, prompt them to choose a valid number of decks
			if (numDecks < 1 || numDecks > 6) {
				System.out.println("Invalid number of decks! Please choose between 1 and 6! ");
				continue;

			}
			// Initialize the deck to be equal to the number of decks chosen by the player,
			// and randomly assign playerMoney to be equal to a random amount of money
			// between $5 and $5,005 dollars, and tell the user how much money
			// they have to bet with
			deck = createDeck(numDecks);
			playerMoney = getRandomMoney(); // Random amount of money ($5-$5000) should be generated
			System.out.println("Your Pot: $" + playerMoney);

			// Does the player have any money to bet?
			// If so, set bet to be equal to the player's input
			while (playerMoney > 0) {
				System.out.println("\nCurrent Pot: $" + playerMoney);
				int bet = getBet();

				// Initializes two lists which will represent the current hand of the player and
				// the dealer
				List<String> playerHand = new ArrayList<>();
				List<String> dealerHand = new ArrayList<>();

				// Initially, the dealer and player will receive two cards from the top of the
				// stack.
				playerHand.add(drawCard());
				dealerHand.add(drawCard());
				playerHand.add(drawCard());
				dealerHand.add(drawCard());

				// After the player has been dealt two cards, the cards will be presented to the
				// player
				// along with the first card of the dealer's hand.
				System.out.println("Your Hand: " + playerHand + " (Total: " + getHandValue(playerHand) + ")");
				System.out.println("Dealer Shows: " + dealerHand.get(0));

				// Upon being dealt two cards, if the sum of the player's cards are 21,
				// then the player automatically wins, and will be presented with a message,
				// and the player will receive twice their initial bet, and then the player
				// will be prompted to enter another bet amount, continuing the game.
				if (getHandValue(playerHand) == 21) {
					System.out.println("You Hit 21! You Win $" + bet * 2 + "\n");
					// When player wins, their bet doubles
					playerMoney += bet * 2;
					wins++;
					showStats();

					continue;
				}

				/*
				 * roundOver will be initialized to false, and until a case occurs which would
				 * end the round, the round will continue.
				 * 
				 * canDoubleDown will be true if the player has at least 2 times their initial
				 * bet in playerMoney.
				 */

				boolean roundOver = false;
				boolean canDoubleDown = playerMoney >= bet * 2 && playerHand.size() <= 2;
				boolean surrender = true;

				// While the round isn't over, prompt the user to hit/stay/double
				// down/surrender.
				while (!roundOver) {
					System.out.print("Choose Action (Hit / Stay / Double Down / Surrender / Split): ");
					String action = scanner.nextLine().toLowerCase();

					switch (action) {
					/*
					 * If the player prompts a hit, another card is dealt to the player, and the sum
					 * is then calculated and checked against conditions that would either cause the
					 * player to bust or win by hitting 21.
					 * 
					 * In either case, the round will be over, and the user will be prompted to
					 * choose a new bet.
					 */
					case "hit":
						hit(playerHand);
						int total = getHandValue(playerHand);
						System.out.println("Your Hand: " + playerHand + " (Total: " + total + ")");
						// If less than 21, you lose
						if (total > 21) {
							System.out.println("You Busted! You Lose $" + bet);
							losses++;
							roundOver = true;
							showStats();
							// If it's e than 21, you win
						} else if (total == 21) {
							System.out.println("You Hit 21! You Win $" + bet * 2);
							playerMoney += bet;
							wins++;
							roundOver = true;
							showStats();
						}
						break;

					/*
					 * If the player prompts a stay, and the dealer has less than a sum of 17, by
					 * the rules of the House in Blackjack the dealer will continue to draw cards.
					 * 
					 * After the dealer is done drawing cards, if the dealer busts, the user will
					 * automatically win the round and receive twice their initial bet.
					 * 
					 * This case will compare the sum of both the player and the dealer, and if the
					 * player wins then they receive twice their initial bet. Otherwise, the player
					 * will lose the bet they wagered if the dealer wins.
					 */
					case "stay":
						while (getHandValue(dealerHand) < 17) {
							dealerHand.add(drawCard());
						}

						if (getHandValue(playerHand) > getHandValue(dealerHand)) {
							System.out.println("Your Hand: " + playerHand + " (Total: " + getHandValue(playerHand)
									+ ") Dealer Hand: " + dealerHand + " (Total: " + getHandValue(dealerHand)
									+ ") You Won $" + bet * 2 + ".");
							playerMoney += bet * 2;
							wins++;
							roundOver = true;
							showStats();

						} else if (getHandValue(dealerHand) > 21) {
							System.out.println("Your Hand: " + playerHand + " (Total: " + getHandValue(playerHand)
									+ ") Dealer Hand: " + dealerHand + " (Total: " + getHandValue(dealerHand)
									+ ") . Dealer Busted. You Won $" + bet * 2 + ". \n");
							playerMoney += bet * 2;
							wins++;
							roundOver = true;
							showStats();

						} else {
							System.out.println("Your Hand: " + playerHand + " (Total: " + getHandValue(playerHand)
									+ ") Dealer Hand: " + dealerHand + " (Total: " + getHandValue(dealerHand)
									+ ") You Lost. \n");
							losses++;
							roundOver = true;
							showStats();
						}
						break;

					/*
					 * If the player prompts a double down, and the player has enough money to do
					 * so, the players bet will increase to twice the amount of their initial bet,
					 * and the player will be dealt one more card.
					 * 
					 * If the player busts upon the draw of the next card, the player will lose
					 * their wagered amount, and the round will begin again so long as the player
					 * has more than $0.
					 * 
					 * If the player does not bust, the dealer will continue to draw cards until
					 * they have a sum of at least 17.
					 * 
					 * After dealer stops drawing, the sum of the dealer and players cards are
					 * compared, and if the player has a higher sum then they will win double the
					 * amount of their wagered bet upon calling double down. Otherwise, the dealer
					 * wins and the player will lose their wagered amount.
					 */
					case "double down":

						if (playerHand.size() > 2) {

							System.out.println("You may only double down with two cards or less!");
							canDoubleDown = false;
							break;
						}

						if (canDoubleDown == true) {

							// If the player can double down, the bet is doubled, and one more card is
							// drawn.
							playerMoney -= bet;
							bet = bet * 2;
							playerHand.add(drawCard());
							System.out
									.println("Your Hand: " + playerHand + " (Total: " + getHandValue(playerHand) + ")");

							// If the player loses, they will lose their bet and the round will start over.
							if (getHandValue(playerHand) > 21) {
								System.out.println("You Busted! You Lose $" + bet + "!\n");
								losses++;
								roundOver = true;
								showStats();
								break;
							}

							// The dealer will continue to draw cards until they have a sum of at least 17.
							while (getHandValue(dealerHand) < 17) {
								dealerHand.add(drawCard());
							}

							// If the player has a higher sum of card than the dealer, they win the round.
							if (getHandValue(playerHand) > getHandValue(dealerHand)) {
								System.out.println("Dealer Hand: " + dealerHand + " (Total: " + getHandValue(dealerHand)
										+ ") You Won $" + bet * 2 + "!\n");
								playerMoney += bet * 2;
								wins++;
								roundOver = true;

							}
							// If the dealer busts, the player wins twice their wagered bet and the round is
							// over.
							else if (getHandValue(dealerHand) > 21) {
								System.out.println("Dealer Hand: " + dealerHand + " (Total: " + getHandValue(dealerHand)
										+ ") . Dealer Busted. You Won $" + bet * 2 + "!\n");
								playerMoney += bet * 2;
								wins++;
								roundOver = true;

							}
							// If neither the dealer or the player has 21 and the dealer has a higher
							// sum, the dealer wins and the player loses their wagered amount.
							else {
								System.out.println("Dealer Hand: " + dealerHand + " (Total: " + getHandValue(dealerHand)
										+ ") You Lost $" + bet + "!\n");
								losses++;
								roundOver = true;
								showStats();
							}

						}
						// If the player doesn't have at least twice the amount they're doubling down
						// on,
						// they will be prompted to enter a valid amount.
						else {
							System.out.println("You do not have enough money to double down! \n");
						}
						break;

					/*
					 * If the player chooses to surrender, they will be presented with a kind (but
					 * gentle) message, and they will immediately lose their wagered amount, ending
					 * the round, prompting them to enter a new bet so long as they have more than
					 * $0.
					 */
					case "surrender":

						if (playerHand.size() > 2) {

							System.out.println("You may only surrender with two cards or less!");
							surrender = false;

						}

						if (surrender == true) {
							System.out.println("You Surrendered! Coward! Your Hand: " + playerHand + " (Total: "
									+ getHandValue(playerHand) + ") Dealer Hand: " + dealerHand + " (Total: "
									+ getHandValue(dealerHand) + ") You Lost $" + bet / 2 + "!\n");
							playerMoney += bet / 2;
							losses++;
							roundOver = true;
							showStats();
							break;
						}

						/*
						 * If the player chooses to split, this case will first verify that the two
						 * cards in the player's hand are equal in value, which are the preconditions
						 * for a split in Blackjack.
						 * 
						 * Assuming the preconditions have been met, it will then create two new lists
						 * of Strings, which represent the new split hands. It will take one of each
						 * card of the player's original hand, and "split" them into two new hands, and
						 * one new card will be drawn into each new hand.
						 * 
						 * The player will then be allowed to hit or stay, beginning with hand 1. After
						 * the player eventually stays, it will move onto hand 2, allowing the player
						 * the same ability to hit or stay.
						 * 
						 * It uses a helper method called splitPlay, which functions the same as a
						 * normal game, however it has conditions which check not only hand 1 but hand 2
						 * as well against the dealer's hand in the end, handling sum value comparisons.
						 */
					case "split":

						if (playerHand.size() == 2 && playerHand.get(0) == playerHand.get(1)) {

							// player bets again on new second hand
							playerMoney -= bet;

							// create new hands and add a card to each
							List<String> playerHand1 = new ArrayList<>();
							List<String> playerHand2 = new ArrayList<>();

							playerHand1.add(playerHand.get(0));
							playerHand2.add(playerHand.get(1));

							playerHand1.add(drawCard());
							playerHand2.add(drawCard());

							System.out.println("\nYou Split! New Hands: \n");
							System.out.println(
									"First Hand: " + playerHand1 + " (Total: " + getHandValue(playerHand1) + ")");
							System.out.println(
									"Second Hand: " + playerHand2 + " (Total: " + getHandValue(playerHand2) + ")");

							// call helper method to complete play
							splitPlay(playerHand1, playerHand2, dealerHand, bet);
							showStats();
							roundOver = true;

						}
						/*
						 * if the cards in the players hand are not the same and they try to split,
						 * prompt them to try a different action
						 */
						else {
							System.out.println("\nYou can't split those cards! Try another action!\n");
						}

					}
				}
			}
		}
	}

	// showStats() handles all recording of game statistics, to include wins, losses
	// and draws.
	static void showStats() {
		System.out.println("\n----Game Stats-----");
		System.out.println("Wins: " + wins);
		System.out.println("Losses: " + losses);
		System.out.println("Draws: " + draws);
		System.out.println("-------------------\n");
	}

	// getRandomMoney() assigns a random integer value representing the player's
	// initial amount of money to bet with. It will use Math.random() to randomly
	// assign a value between $5 and $5000.
	static int getRandomMoney() {
		return (int) (Math.random() * 5000) + 5; // Random number between 5 and 5000
	}

	/*
	 * getBet() prompts the user to enter a wager for the round, and will check
	 * conditions to make sure that the wager is valid, otherwise it will prompt the
	 * user to enter a valid wager.
	 */
	static int getBet() {
		while (true) {
			System.out.print("Enter Your Wager: ");
			try {
				int bet = Integer.parseInt(scanner.nextLine());
				if (bet >= 1 && bet <= playerMoney) {
					playerMoney -= bet;
					return bet;
				} else {
					System.out.println("Bet must be between $1 and $" + playerMoney + "!\n");
				}

			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid number!");
			}
		}
	}

	/*
	 * createDeck() will receive an integer representing the number of decks the
	 * player chose upon intiialization. It will then create a stack, shuffling the
	 * cards and placing them into the stack to then be drawn upon.
	 */
	static Stack<String> createDeck(int numDecks) {
		List<String> baseDeck = new ArrayList<>();
		String[] cards = { "A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K" };
		for (int d = 0; d < numDecks; d++) {
			for (String card : cards) {
				for (int i = 0; i < 4; i++) { // Each card appears 4 times (once per suit)
					baseDeck.add(card);
				}
			}
		}
		Collections.shuffle(baseDeck);
		Stack<String> stack = new Stack<>();
		stack.addAll(baseDeck);
		return stack;
	}

	// drawCard() will remove one card from the top of the shuffled stack (deck) and
	// present it to the user.
	static String drawCard() {
		if (deck.isEmpty())
			deck = createDeck(6); // Reset deck if empty
		return deck.pop();// The card on top gets drawn
	}

	// hit() will remove another card from the top of the shuffled stack (deck) and
	// will present it to the user.
	static void hit(List<String> hand) {
		hand.add(drawCard());
		System.out.println("You Drew: " + hand.get(hand.size() - 1)); // Lets the player know which card was drawn
	}

	// getHandValue() will concatenate string values and map them to specific
	// integer values. It will treat
	// Aces as either a 1 or 11.
	static int getHandValue(List<String> hand) {
		int value = 0, aces = 0;
		for (String card : hand) {
			if (card.equals("A")) {
				value += 11;
				aces++;
			} else if ("JQK".contains(card)) {
				value += 10;
			} else {
				value += Integer.parseInt(card);
			}
		}
		while (value > 21 && aces > 0) {
			value -= 10;
			aces--;
		}
		return value;
	}

	// splitPlay() handles all cases in which a player chooses to split. It handles
	// all hit stay cases
	// for each of the new player's hands, and checks preconditions which would
	// constitute a win according to
	// previously mentioned funcitonality in earlier comments discussed above.
	public static void splitPlay(List<String> hand1, List<String> hand2, List<String> dealerHand, int bet) {

		boolean roundOver = false;
		boolean hand1Over = false;
		boolean hand2Over = false;

		while (!roundOver) {

			// While the first hand is being played, allows the player to hit/stay on hand
			// one
			while (!hand1Over) {
				System.out.println("Choose Action for First Hand (Hit / Stay):");
				String action = scanner.nextLine().toLowerCase();

				switch (action) {
				case "hit":
					hit(hand1);
					int total = getHandValue(hand1);
					System.out.println("First Hand: " + hand1 + " (Total: " + total + ")");
					// If the player busts, hand one is over, and hand two will now be played
					if (total > 21) {
						System.out.println("You Busted! You Lose $" + bet + "!\n");
						hand1Over = true;

						// If the player hits 21, the player wins that hand, and hand two will now be
						// played
					} else if (total == 21) {
						System.out.println("You Hit 21! You Win $" + bet * 2 + "!\n");
						playerMoney += bet * 2;
						hand1Over = true;

					}
					break;
				// If the player chooses to stay, hand one will be over, and hand two will now
				// be played
				case "stay":
					hand1Over = true;

				}

			}
			
			System.out.println("Next Hand... \n");
			
			// After the player plays hand one, allows the player to hit/stay on hand two
			while (!hand2Over) {
				
				System.out.println("Choose Action for Second Hand (Hit / Stay):");
				System.out.println("Second Hand: " + hand2 + " Total: (" + getHandValue(hand2) + ")");
				String action = scanner.nextLine().toLowerCase();

				switch (action) {
				case "hit":
					hit(hand2);
					int total = getHandValue(hand2);
					System.out.println("Your Hand: " + hand2 + " (Total: " + total + ")");
					// If the player busts, hand two is over, and conditions will be checked for a
					// win.
					if (total > 21) {
						System.out.println("You Busted! You Lose $" + bet + "!\n");
						hand2Over = true;

						// If the player hits 21, the player wins that hand
					} else if (total == 21) {
						System.out.println("You Hit 21! You Win $" + bet * 2 + "!\n");
						hand2Over = true;

					}
					break;

				case "stay":
					hand2Over = true;

				}

			}
			// If the player busts on both hands, the player will lose 2 rounds, and a new
			// round will begin assuming they have more money to wager.
			if (getHandValue(hand1) > 21 && getHandValue(hand2) > 21) {
				System.out.println("You Busted BOTH Hands! OUCH!");
				losses += 2;
				roundOver = true;
				break;
			}

			// The dealer will continue to draw cards until they have a sum of at least 17.
			while (getHandValue(dealerHand) < 17) {
				dealerHand.add(drawCard());
			}

			// Print out both player's hands and dealer's hands
			System.out.println("Your Hands: " + hand1 + "(Total: " + getHandValue(hand1) + "), " + hand2 + "(Total: "
					+ getHandValue(hand2) + ").");
			System.out.println("Dealer Hand: " + dealerHand + "(Total: " + getHandValue(dealerHand) + ")");

			// If the dealer busts and both player's hands are <= 21,
			// dealer busts, and the player will win 4 times their original bet
			// since they won both hands, the round will end, and game stats will be
			// updated.
			if (getHandValue(dealerHand) > 21 && getHandValue(hand1) <= 21 && getHandValue(hand2) <= 21) {

				System.out.println("Dealer Busted!");
				System.out.println("You Won Both Hands! You Win $" + bet * 4 + "!\n");
				playerMoney += bet * 4;
				wins += 2;
				roundOver = true;
				break;

			}
			// If the dealer busts and the player's first hand busted,
			// the player will win 2 times their original bet since they won one hand,
			// the round will end, and the game stats will be updated appropriately.
			else if (getHandValue(dealerHand) > 21 && getHandValue(hand1) > 21 && getHandValue(hand2) <= 21) {

				System.out.println("Dealer Busted!");
				System.out.println("You Won ONE Hand! You Win $" + bet * 2 + "!\n");
				playerMoney += bet * 2;
				wins++;
				losses++;
				roundOver = true;
				break;
			}
			// If the dealer busts and the player's second hand busted,
			// the player will win 2 times their original bet since they won one hand,
			// the round will end, and the game stats will be updated appropriately.
			else if (getHandValue(dealerHand) > 21 && getHandValue(hand1) <= 21 && getHandValue(hand2) > 21) {

				System.out.println("Dealer Busted!");
				System.out.println("You Won ONE Hand! You Win $" + bet * 2 + "!\n");
				playerMoney += bet * 2;
				wins++;
				losses++;
				roundOver = true;
				break;
			}
			// If the dealer beats both player's hands, the player will lose twice their
			// original bet,
			// the round will end, and the game stats will be updated appropriately.
			else if (getHandValue(dealerHand) >= getHandValue(hand1) && getHandValue(dealerHand) >= getHandValue(hand2)) {

				System.out.println("You Lost BOTH Hands!");
				System.out.println("You lost $" + bet * 2 + "!\n");
				losses += 2;
				roundOver = true;
				break;

			}
			// If neither the dealer nor player busts any hand, and both player's hands beat
			// the dealers, the player will win four times their original bet, the round
			// will end,
			// and the game stats will be updated appropriately.
			else if (getHandValue(dealerHand) < getHandValue(hand1) && getHandValue(dealerHand) < getHandValue(hand2)) {

				System.out.println("You Won BOTH Hands!");
				System.out.println("You Won $" + bet * 4 + "!\n");
				playerMoney += bet * 4;
				wins += 2;
				roundOver = true;
				break;

			}
			// If the dealer beats one of the player's hands, the player will win twice
			// their
			// original bet, the round will end and the game stats will be updated
			// appropriately.
			else if (getHandValue(dealerHand) >= getHandValue(hand1) && getHandValue(dealerHand) < getHandValue(hand2)) {

				System.out.println("You Won ONE Hand!");
				System.out.println("You Won $" + bet * 2 + "!\n");
				playerMoney += bet * 2;
				wins++;
				losses++;
				roundOver = true;
				break;

			}
			// If the dealer beats one of the player's hands, the player will win twice
			// their
			// original bet, the round will end and the game stats will be updated
			// appropriately.
			else if (getHandValue(dealerHand) < getHandValue(hand1) && getHandValue(dealerHand) >= getHandValue(hand2)) {
				System.out.println("You Won ONE Hand!");
				System.out.println("You Won $" + bet * 2 + "!\n");
				playerMoney += bet * 2;
				wins++;
				losses++;
				roundOver = true;
				break;

			}
		}
	}
}
