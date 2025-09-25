package nz.ac.canterbury.seng302.homehelper.record;

import nz.ac.canterbury.seng302.homehelper.enums.HopRollGameStatus;

import java.math.BigDecimal;

/**
 * Represents a successful response to a Dice Den wager request, providing information
 * about the updated user balances, the game outcome, and additional game-related details.
 *
 * This record is a subclass of the sealed interface {@code DiceDenGameResponse}.
 *
 * @param userPointBalance  the updated balance of user points after the wager is processed
 * @param userTicketBalance the updated balance of user tickets after the wager is processed
 * @param winnings          the amount of winnings, if any, from the wager
 * @param status            the outcome of the game represented by {@code HopRollGameStatus}
 * @param resultMessage     a message providing details about the result of the wager and game
 * @param drawnNumber       the number that was drawn during the game to determine the result
 */
public record ValidDiceDenResponse(BigDecimal userPointBalance,
                                   long userTicketBalance,
                                   BigDecimal winnings ,
                                   HopRollGameStatus status,
                                   String resultMessage,
                                   int drawnNumber) implements DiceDenGameResponse {
}