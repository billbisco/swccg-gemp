package com.gempukku.swccgo.cards.set8.light;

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
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_045_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("covert", "8_45");
					put("tydirium", "8_79");
					put("xwing", "1_146");
					put("luke", "1_19");
					put("scout", "3_16");
					put("midge", "9_11");
					put("trooper", "1_28");
					put("blaster", "1_152");
					put("system", "1_127");
					put("site", "1_129");
					put("shuttle", "2_75");
				}},
				new HashMap<>() {{
					put("tie", "1_304");
					put("slave", "5_177");
					put("ig", "4_101");
					put("fett", "5_91");
					put("jabba", "6_109");
				}},
				20,
				20,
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
	public void CovertLandingStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("covert").getBlueprint();
		assertEquals("Covert Landing", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
			add(Icon.ENDOR);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
	}

	private int BattleDestinies(String ship) {
		var scn = GetScenario();
		var system = scn.GetLSCard("system");
		scn.StartGame();
		scn.MoveLocationToTable(system);
		scn.MoveCardsToLocation(system, scn.GetLSCard(ship), scn.GetDSCard("tie"));
		scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("luke"));
		scn.MoveCardsToLSHand(scn.GetLSCard("covert"));
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSInitiateBattle(system);
		scn.PassAllResponses();
		int before = scn.GetLSBattleDestinyCount();
		for (int i = 0; i < 4 && !scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("covert")); i++) return 0;
		scn.LSPlayUsedInterrupt(scn.GetLSCard("covert"));
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("covert"));
		return scn.GetLSBattleDestinyCount() - before;
	}

	@Test
	public void CovertLandingUsedAddsBattleDestinyWithYourShuttle() {
		assertEquals(1, BattleDestinies("tydirium"));
		assertEquals(0, BattleDestinies("xwing"));
	}

	@Test
	public void CovertLandingUsedAddsBattleDestinyWithYourShuttleVehicle() {
		var scn = GetScenario();
		var site = scn.GetDSStartingLocation();
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetLSCard("shuttle"), scn.GetDSCard("jabba"));
		scn.MoveCardsToLSHand(scn.GetLSCard("covert"));
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();
		assertTrue(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("covert")));
	}

	private VirtualTableScenario Land(boolean opponentThere) {
		var scn = GetScenario();
		var system = scn.GetLSCard("system");
		var site = scn.GetLSCard("site");
		var tydirium = scn.GetLSCard("tydirium");
		scn.StartGame();
		scn.MoveLocationToTable(system);
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(system, tydirium);
		scn.BoardAsPilot(tydirium, scn.GetLSCard("luke"));
		if (opponentThere) scn.MoveCardsToLocation(site, scn.GetDSCard("jabba"));
		scn.MoveCardsToLSHand(scn.GetLSCard("covert"));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(10);
		scn.SkipToPhase(Phase.MOVE);
		scn.LSUseCardAction(tydirium, "Land");
		scn.LSChooseCard(site);
		for (int i = 0; i < 12 && !(scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("landed")); i++) {
			if (scn.DecisionAvailable(scn.GetDecidingPlayer(), " action or Pass")) break;
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		assertAtLocation(site, tydirium);
		return scn;
	}

	@Test
	public void CovertLandingLostDeploysScoutsAndTheirWeaponsAboard() {
		var scn = Land(false);
		var tydirium = scn.GetLSCard("tydirium");
		var scout = scn.GetLSCard("scout");
		var blaster = scn.GetLSCard("blaster");
		scn.MoveCardsToTopOfLSReserveDeck(scout, blaster, scn.GetLSCard("trooper"), scn.GetLSCard("midge"));
		scn.LSPlayLostInterrupt(scn.GetLSCard("covert"));
		scn.PassAllResponses();
		//test1: scouts only
		assertTrue(mayChoose(scn, VirtualTableScenario.LS, scout)); //test1
		assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("trooper"))); //test1
		scn.LSChooseCard(scout);
		for (int i = 0; i < 12 && !mayChoose(scn, VirtualTableScenario.LS, blaster); i++) scn.PassAllResponsesUntil("Choose");
		//test2: then a weapon on that scout
		scn.LSChooseCard(blaster);
		scn.PassAllResponses();
		assertTrue(scn.IsAboard(tydirium, scout)); //test2
		assertTrue(scn.IsAttachedTo(scout, blaster)); //test2
	}

	@Test
	public void CovertLandingLostNeedsSiteWithoutOpponentsPresence() {
		assertTrue(Land(false).LSCardPlayAvailable(Land(false).GetLSCard("covert")));
		assertFalse(LandedOffer(Land(true)));
	}

	private boolean LandedOffer(VirtualTableScenario scn) {
		return scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("covert"));
	}

	@Test
	public void CovertLandingLostIsNotPlayedWhenOpponentsStarfighterLands() {
		//IG-88 has no presence, so the opponent has none at the site
		var scn = GetScenario();
		var system = scn.GetLSCard("system");
		var site = scn.GetLSCard("site");
		var slave = scn.GetDSCard("slave");
		scn.StartGame();
		scn.MoveLocationToTable(system);
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(system, slave);
		scn.BoardAsPilot(slave, scn.GetDSCard("ig"));
		scn.MoveCardsToLSHand(scn.GetLSCard("covert"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(4);
		scn.SkipToPhase(Phase.MOVE);
		scn.DSUseCardAction(slave, "Land");
		scn.DSChooseCard(site);
		for (int i = 0; i < 12 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), " action or Pass"); i++) {
			if (scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("Optional responses")) assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("covert")));
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		assertAtLocation(site, slave);
	}
}
