package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_14_067_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("transport", "3_65");
					put("xwing", "1_146");
					put("torpedoes", "1_158");
					put("leia", "1_17");
					put("luke", "1_19");
					put("han", "5_1");
					put("tibrin", "6_87");
				}},
				new HashMap<>() {{
					put("shield", "14_67");
					put("droid", "12_181");
					put("cannons", "14_127");
					put("tie", "1_304");
					put("tatooine", "1_289");
					put("bespin", "5_164");
					put("jabba", "6_109");
					put("vader", "1_168");
					put("isd", "1_302");
					put("plaza", "5_173");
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
	public void NothingCanGetThroughOurShieldStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("shield").getBlueprint();
		assertEquals("Nothing Can Get Through Our Shield", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(6, card.getDestiny(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.ADMIRALS_ORDER);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.ADMIRALS_ORDER);
			add(Icon.THEED_PALACE);
			add(Icon.EPISODE_I);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
	}

	private VirtualTableScenario Start(boolean withOrder) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
		if (withOrder) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
		return scn;
	}

	@Test
	public void NothingCanGetThroughOurShieldReducesForfeitOfNonPilotsAboardStarships() {
		var scn = Start(true);
		var leia = scn.GetLSCard("leia");
		var luke = scn.GetLSCard("luke");
		var jabba = scn.GetDSCard("jabba");
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia, luke, jabba);
		assertEquals(6, scn.GetForfeit(leia));
		assertEquals(7, scn.GetForfeit(jabba));
		scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("transport"), scn.GetDSCard("isd"));
		scn.BoardAsPassenger(scn.GetLSCard("transport"), leia, luke);
		scn.BoardAsPassenger(scn.GetDSCard("isd"), jabba);
		assertEquals(2, scn.GetForfeit(leia));
		assertEquals(3, scn.GetForfeit(jabba));
		//a pilot is not affected, even as a passenger
		assertEquals(7, scn.GetForfeit(luke));
	}

	private int ForceLostWhenDarkStarshipIsHit(boolean withOrder) {
		var scn = Start(withOrder);
		var xwing = scn.GetLSCard("xwing");
		var tie = scn.GetDSCard("tie");
		scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), xwing, tie);
		scn.AttachCardsTo(xwing, scn.GetLSCard("torpedoes"));
		scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSCard("tatooine"));
		int before = scn.GetDSLostPileCount();
		scn.LSUseCardAction(scn.GetLSCard("torpedoes"));
		if (scn.LSHasCardChoiceAvailable(tie)) scn.LSChooseCard(tie);
		scn.PrepareLSDestiny(7);
		scn.PassAllResponses();
		while (scn.AwaitingDSForceLossPayment()) scn.DSPayForceLossFromReserveDeck();
		assertTrue(tie.isHit());
		return scn.GetDSLostPileCount() - before;
	}

	@Test
	public void NothingCanGetThroughOurShieldMakesOwnerOfHitStarshipLoseOneForce() {
		assertEquals(1, ForceLostWhenDarkStarshipIsHit(true));
		assertEquals(0, ForceLostWhenDarkStarshipIsHit(false));
	}

	@Test
	public void NothingCanGetThroughOurShieldMakesOpponentLoseTwoForceToDroidStarfighterLaserCannons() {
		var scn = Start(true);
		var xwing = scn.GetLSCard("xwing");
		var droid = scn.GetDSCard("droid");
		scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), xwing, droid);
		scn.AttachCardsTo(droid, scn.GetDSCard("cannons"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(4);
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
		scn.PassAllResponses();
		int before = scn.GetLSLostPileCount();
		scn.DSUseCardAction(scn.GetDSCard("cannons"));
		if (scn.DSHasCardChoiceAvailable(xwing)) scn.DSChooseCard(xwing);
		scn.PrepareDSDestiny(7);
		scn.PassAllResponses();
		while (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
		assertTrue(xwing.isHit());
		assertEquals(2, scn.GetLSLostPileCount() - before);
	}

	@Test
	public void NothingCanGetThroughOurShieldGivesImmunityWhereYouHaveOnlyTradeFederationStarships() {
		var scn = Start(true);
		var droid = scn.GetDSCard("droid");
		var tie = scn.GetDSCard("tie");
		scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), droid);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
		assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), droid), scn.epsilon);
		scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), tie);
		assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), droid), scn.epsilon);
		assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tie), scn.epsilon);
	}

	private boolean HanMayCancelBattleDestiny(boolean occupySystem) {
		var scn = GetScenario();
		var bespin = scn.GetDSCard("bespin");
		var plaza = scn.GetDSCard("plaza");
		scn.StartGame();
		scn.MoveLocationToTable(bespin);
		scn.MoveLocationToTable(plaza);
		scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
		if (occupySystem) scn.MoveCardsToLocation(bespin, scn.GetDSCard("tie"));
		scn.MoveCardsToLocation(plaza, scn.GetDSCard("vader"), scn.GetLSCard("han"));
		scn.SkipToLSTurn(Phase.ACTIVATE);
		scn.LSActivateForceCheat(4);
		scn.SkipToDSTurn(Phase.BATTLE);
		scn.LSActivateForceCheat(4);
		scn.DSInitiateBattle(plaza);
		scn.SkipToPowerSegment();
		scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
		scn.DSChooseYes();
		for (int i = 0; i < 12 && scn.GetDSTotalDestiny() == 0; i++) {
			if (scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("han"))) return true;
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		return false;
	}

	@Test
	public void NothingCanGetThroughOurShieldKeepsYourBattleDestinyFromBeingCanceled() {
		assertFalse(HanMayCancelBattleDestiny(true));
		assertTrue(HanMayCancelBattleDestiny(false));
	}
}
