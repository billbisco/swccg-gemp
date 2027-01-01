package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_2_049_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("grim", "2_49");
				}},
				new HashMap<>() {{
					put("molator", "1_225");
					put("vader", "1_168");
					put("jabba", "6_109");
				}},
				25,
				25,
				StartingSetup.DefaultLSGroundLocation,
				StartingSetup.DefaultDSGroundLocation,
				StartingSetup.NoLSStartingInterrupts,
				StartingSetup.NoDSStartingInterrupts,
				StartingSetup.NoLSShields,
				StartingSetup.NoDSShields,
				VirtualTableScenario.Open
		);
	}

	@Test
	public void GrimtaashStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("grim").getBlueprint();
		assertEquals("Grimtaash", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
			add(Icon.A_NEW_HOPE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.DEJARIK);
		}});
		assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
		assertEquals(Rarity.C2, card.getRarity());
	}

	private VirtualTableScenario Start(int cards) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLSHand(scn.GetLSCard("grim"));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(6);
		for (var card : new ArrayList<>(scn.GetDSHand())) scn.MoveCardsToTopOfDSReserveDeck((PhysicalCardImpl) card);
		for (int i = 1; i <= cards; i++) scn.MoveCardsToDSHand(scn.GetDSFiller(i));
		scn.SkipToPhase(Phase.CONTROL);
		return scn;
	}

	@Test
	public void GrimtaashUsedPlacesAllButEightInUsedPile() {
		var scn = Start(13);
		assertEquals(13, scn.GetDSHandCount());
		int used = scn.GetDSUsedPileCount();
		scn.LSPlayUsedInterrupt(scn.GetLSCard("grim"));
		scn.PassAllResponses();
		assertEquals(8, scn.GetDSHandCount());
		assertEquals(used + 5, scn.GetDSUsedPileCount());
		assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("grim"));
	}

	@Test
	public void GrimtaashUsedNeedsThirteenCardsInOpponentsHand() {
		var scn = Start(12);
		assertEquals(12, scn.GetDSHandCount());
		assertFalse(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("grim")));
	}

	@Test
	public void GrimtaashLostMakesDuplicatesInOpponentsHandLost() {
		var scn = Start(3);
		scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("jabba"));
		int force = scn.GetLSForcePileCount();
		scn.LSPlayLostInterrupt(scn.GetLSCard("grim"));
		for (int i = 0; i < 30 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), " action or Pass"); i++) {
			if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoicesAvailable(scn.GetDSFiller(1))) scn.DSChooseCard(scn.GetDSFiller(1));
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
		//the three stormtroopers are lost, the single cards stay
		assertEquals(2, scn.GetDSHandCount());
		assertInHand(scn.GetDSCard("vader"), scn.GetDSCard("jabba"));
		assertEquals(3, scn.GetDSLostPileCount());
		assertEquals(force - 4, scn.GetLSForcePileCount());
	}

	@Test
	public void GrimtaashLostCancelsMolator() {
		var scn = Start(0);
		scn.MoveCardsToDSSideOfTable(scn.GetDSCard("molator"));
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSPlayCard(scn.GetLSCard("grim"), "Molator");
		scn.LSChooseCard(scn.GetDSCard("molator"));
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("molator"));
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("grim"));
	}
}
