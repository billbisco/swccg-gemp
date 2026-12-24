package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_270_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("xwing", "1_146");
					put("republic", "14_58");
					put("transport", "3_65");
				}},
				new HashMap<>() {{
					put("roll", "1_270");
					put("tie", "1_304");
					put("bomber", "4_173");
				}},
				20,
				20,
				StartingSetup.DefaultLSSpaceSystem,
				StartingSetup.DefaultDSSpaceSystem,
				StartingSetup.NoLSStartingInterrupts,
				StartingSetup.NoDSStartingInterrupts,
				StartingSetup.NoLSShields,
				StartingSetup.NoDSShields,
				VirtualTableScenario.Open
		);
	}

	@Test
	public void TallonRollStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("roll").getBlueprint();
		assertEquals("Tallon Roll", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.USED, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.C2, card.getRarity());
	}

	private VirtualTableScenario TallonRoll(int yourDestiny, int opponentsDestiny) {
		var scn = GetScenario();
		var tie = scn.GetDSCard("tie");
		var xwing = scn.GetLSCard("xwing");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie, xwing);
		scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSPlayCard(scn.GetDSCard("roll"));
		assertTrue(scn.DSHasCardChoiceAvailable(tie));
		scn.DSChooseCard(tie);
		scn.DSChooseCard(xwing);
		scn.PrepareDSDestiny(yourDestiny);
		scn.PrepareLSDestiny(opponentsDestiny);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("roll"));
		return scn;
	}

	@Test
	public void TallonRollMakesOpponentWithLowestTotalLoseStarfighter() {
		//1 + power 1 + maneuver 3 = 5 against 1 + power 3 = 4
		var scn = TallonRoll(1, 1);
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing"));
		assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
	}

	@Test
	public void TallonRollMakesYouLoseStarfighterWithLowestTotal() {
		//1 + 4 = 5 against 3 + 3 = 6
		var scn = TallonRoll(1, 3);
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie"));
		assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"));
	}

	@Test
	public void TallonRollTieLosesNeitherStarfighter() {
		//1 + 4 = 5 against 2 + 3 = 5
		var scn = TallonRoll(1, 2);
		assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
	}

	private boolean Playable(String yours, String theirs, boolean sameSystem) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(yours));
		scn.MoveCardsToLocation(sameSystem ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard(theirs));
		scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
		scn.SkipToDSTurn(Phase.CONTROL);
		return scn.DSCardPlayAvailable(scn.GetDSCard("roll"));
	}

	@Test
	public void TallonRollNeedsYourTieLnAndRebelStarfighterPresentTogether() {
		assertTrue(Playable("tie", "xwing", true));
		assertFalse(Playable("tie", "xwing", false));
		//a TIE/sa is not a TIE/ln; a Republic starfighter and a capital starship are not Rebel starfighters
		assertFalse(Playable("bomber", "xwing", true));
		assertFalse(Playable("tie", "republic", true));
		assertFalse(Playable("tie", "transport", true));
	}
}
