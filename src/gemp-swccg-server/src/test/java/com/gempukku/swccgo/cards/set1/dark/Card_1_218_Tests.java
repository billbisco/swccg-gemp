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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_218_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("xwing", "1_146");
					put("transport", "3_65");
					put("artoo", "2_14");
				}},
				new HashMap<>() {{
					put("lost", "1_218");
					put("tie", "1_304");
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
	public void IveLostArtooStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("lost").getBlueprint();
		assertEquals("I've Lost Artoo!", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(5, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.EFFECT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.EFFECT);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.U1, card.getRarity());
	}

	private VirtualTableScenario Deploy(boolean artooAboard, String target, int destiny) {
		var scn = GetScenario();
		var lost = scn.GetDSCard("lost");
		var ship = scn.GetLSCard(artooAboard ? "transport" : "xwing");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ship, scn.GetDSCard("tie"));
		if (artooAboard) scn.BoardAsPassenger(ship, scn.GetLSCard("artoo"));
		scn.MoveCardsToDSHand(lost);
		scn.SkipToDSTurn(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.DSDeployCard(lost);
		//a TIE/ln has no nav computer
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
		scn.DSChooseCard(ship);
		if (artooAboard) {
			scn.DSExpectDecision("Choose target");
			scn.DSChoose(target);
			if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("artoo"))) scn.DSChooseCard(scn.GetLSCard("artoo"));
		}
		scn.PrepareDSDestiny(destiny);
		scn.PassAllResponses();
		assertEquals(force - 1, scn.GetDSForcePileCount());
		return scn;
	}

	@Test
	public void IveLostArtooMakesAstromechAndItselfLostWhenDestinyIsMoreThanOne() {
		var scn = Deploy(true, "Astromech Droid", 2);
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("artoo"), scn.GetDSCard("lost"));
		assertEquals(1, scn.GetIconCount(scn.GetLSCard("transport"), Icon.NAV_COMPUTER));
	}

	@Test
	public void IveLostArtooOnlyLosesItselfWhenDestinyIsOne() {
		var scn = Deploy(true, "Astromech Droid", 1);
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("lost"));
		assertTrue(scn.IsAttachedTo(scn.GetLSCard("transport"), scn.GetLSCard("artoo")));
	}

	@Test
	public void IveLostArtooCancelsNavComputerAndLetsAnAstromechBeAdded() {
		var scn = Deploy(false, null, 2);
		var xwing = scn.GetLSCard("xwing");
		var artoo = scn.GetLSCard("artoo");
		//test1: nav computer canceled and Effect stays
		assertEquals(0, scn.GetIconCount(xwing, Icon.NAV_COMPUTER)); //test1
		assertTrue(scn.IsAttachedTo(xwing, scn.GetDSCard("lost"))); //test1
		//test2: one astromech may be added
		scn.MoveCardsToLSHand(artoo);
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSDeployCard(artoo);
		assertTrue(scn.LSHasCardChoiceAvailable(xwing)); //test2
	}

	@Test
	public void IveLostArtooKeepsNavComputerWhenDestinyIsOne() {
		var scn = Deploy(false, null, 1);
		assertEquals(1, scn.GetIconCount(scn.GetLSCard("xwing"), Icon.NAV_COMPUTER));
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("lost"));
		scn.MoveCardsToLSHand(scn.GetLSCard("artoo"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		assertFalse(scn.LSDeployAvailable(scn.GetLSCard("artoo")) && ShipOffered(scn));
	}

	private boolean ShipOffered(VirtualTableScenario scn) {
		scn.LSDeployCard(scn.GetLSCard("artoo"));
		return scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing"));
	}
}
