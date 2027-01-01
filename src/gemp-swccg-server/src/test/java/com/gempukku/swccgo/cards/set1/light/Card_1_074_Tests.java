package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_074_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("collision", "1_74");
					put("xwing", "1_146");
				}},
				new HashMap<>() {{
					put("tie", "1_304");
					put("tie2", "1_304");
					put("isd", "1_302");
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
	public void CollisionStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("collision").getBlueprint();
		assertEquals("Collision!", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.LOST, card.getCardSubtype());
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

	private VirtualTableScenario Play(int destiny, int force) {
		var scn = GetScenario();
		var system = scn.GetDSStartingLocation();
		scn.StartGame();
		scn.MoveCardsToLocation(system, scn.GetDSCard("tie"), scn.GetDSCard("isd"), scn.GetLSCard("xwing"));
		scn.MoveCardsToLSHand(scn.GetLSCard("collision"));
		scn.SkipToLSTurn(Phase.CONTROL);
		int before = scn.GetLSForcePileCount();
		scn.LSPlayCard(scn.GetLSCard("collision"));
		scn.LSChooseCard(system);
		scn.LSChooseCards(scn.GetDSCard("tie"), scn.GetDSCard("isd"));
		scn.PrepareLSDestiny(destiny);
		scn.PassAllResponses();
		assertEquals(before - force, scn.GetLSForcePileCount());
		return scn;
	}

	@Test
	public void CollisionMakesOpponentChooseOneOfTheStarshipsToLose() {
		var scn = Play(1, 1);
		assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("tie"), scn.GetDSCard("isd")));
		scn.DSChooseCard(scn.GetDSCard("tie"));
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie"));
		assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"), scn.GetLSCard("xwing"));
	}

	@Test
	public void CollisionFailsWhenDestinyEqualsNumberOfStarships() {
		var scn = Play(2, 1);
		assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"), scn.GetDSCard("tie"));
		assertTrue(scn.AwaitingDSControlPhaseActions());
	}

	@Test
	public void CollisionNeedsTwoOpponentsStarshipsAtSameSystem() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tie2"));
		scn.MoveCardsToLSHand(scn.GetLSCard("collision"));
		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("collision")));
	}
}
