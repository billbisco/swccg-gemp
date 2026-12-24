package com.gempukku.swccgo.cards.set3.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_127_Tests {
	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>()
				{{
					put("trooper1", "1_028");
					put("trooper2", "1_028");
                    put("blaster", "1_152");
                    put("effect", "1_61");
                    put("falcon", "1_143");
                    put("han", "1_11");
}},
				new HashMap<>()
				{{
					put("kissWookiee", "3_127");
                    put("dsTrooper", "1_194");
                    put("system", "1_289");
}},
				10,
				10,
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
	public void IdJustAsSoonKissAWookieeStatsAndKeywordsAreCorrect() {
		/**
		 * Title: I'd Just As Soon Kiss A Wookiee
		 * Uniqueness: Unique
		 * Side: Dark
		 * Type: Interrupt
		 * Subtype: Lost
		 * Destiny: 2
		 * Icons: Hoth, Interrupt
		 * Game Text: Use 3 Force to place an opponent's just deployed character, starship, vehicle, weapon, or device in
		 *         opponent's hand. On opponent's next turn, that card (or one card of same title) may deploy for free.
		 * Set: Hoth
		 * Rarity: C2
		 */
		var scn = GetScenario();
		var card = scn.GetDSCard("kissWookiee").getBlueprint();

		assertEquals("I'd Just As Soon Kiss A Wookiee", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		assertEquals(CardSubtype.LOST, card.getCardSubtype());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
			add(Icon.HOTH);
		}});
		assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
		assertEquals(Rarity.C2, card.getRarity());
	}

	@Test
	public void IdJustAsSoonKissAWookieeUses3ForceToReturnAJustDeployedCardToHand() {
		var scn = GetScenario();
		var interrupt = scn.GetDSCard("kissWookiee");
		var trooper = scn.GetLSCard("trooper1");

		DeployTrooper(scn, trooper);
		int forcePile = scn.GetDSForcePileCount();
		assertTrue(scn.DSCardPlayAvailable(interrupt));
		scn.DSPlayCard(interrupt);
		scn.PassAllResponses();

		assertEquals(forcePile - 3, scn.GetDSForcePileCount());
		assertInHand(trooper);
		assertInZone(Zone.LOST_PILE, interrupt);
	}

	@Test
	public void IdJustAsSoonKissAWookieeLetsReturnedCardDeployForFreeOrAtNormalCostNextTurn() {
		var scn = GetScenario();
		var trooper = scn.GetLSCard("trooper1");

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToLSTurn(Phase.DEPLOY);

		assertEquals(2, DeployActionCount(scn, trooper));
		assertTrue(scn.LSCardActionAvailable(trooper, "Deploy for free"));
	}

	@Test
	public void IdJustAsSoonKissAWookieeFreeRedeployUsesNoForce() {
		var scn = GetScenario();
		var trooper = scn.GetLSCard("trooper1");
		var site = scn.GetLSStartingLocation();

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int forcePile = scn.GetLSForcePileCount();
		scn.LSUseCardAction(trooper, "Deploy for free");
		scn.LSChooseCard(site);
		scn.PassAllResponses();

		assertAtLocation(site, trooper);
		assertEquals(forcePile, scn.GetLSForcePileCount());
	}

	@Test
	public void IdJustAsSoonKissAWookieeNormalRedeployUsesPrintedForce() {
		var scn = GetScenario();
		var trooper = scn.GetLSCard("trooper1");
		var site = scn.GetLSStartingLocation();

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int forcePile = scn.GetLSForcePileCount();
		scn.LSUseCardAction(trooper, "Deploy for 1 Force");
		scn.LSChooseCard(site);
		scn.PassAllResponses();

		assertAtLocation(site, trooper);
		assertEquals(forcePile - 1, scn.GetLSForcePileCount());
	}

	private void DeployTrooper(VirtualTableScenario scn, PhysicalCardImpl trooper) {
		scn.StartGame();
		scn.MoveCardsToDSHand(scn.GetDSCard("kissWookiee"));
		scn.MoveCardsToLSHand(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));
		scn.LSActivateForceCheat(5);
		scn.DSActivateForceCheat(5);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSDeployCard(trooper);
		scn.LSChooseCard(scn.GetLSStartingLocation());
		scn.PassForceUseResponses();
	}

	private void ReturnTrooperToHand(VirtualTableScenario scn, PhysicalCardImpl trooper) {
		DeployTrooper(scn, trooper);
		scn.DSPlayCard(scn.GetDSCard("kissWookiee"));
		scn.PassAllResponses();
	}

	private int DeployActionCount(VirtualTableScenario scn, PhysicalCardImpl card) {
		return scn.GetADParamEqualsCount(scn.LS, "cardId", String.valueOf(card.getCardId()));
	}

	@Test
	public void IdJustAsSoonKissAWookieeNeedsThreeForce() {
		var scn = GetScenario();
		//test1: with 3 Force it may be played
		//test2: with 2 Force it may not

		scn.StartGame();
		scn.MoveCardsToDSHand(scn.GetDSCard("kissWookiee"));
		scn.MoveCardsToLSHand(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.EnsureDSForcePile(3);
		scn.DrainDSForcePileTo(3);
		scn.LSDeployCard(scn.GetLSCard("trooper1"));
		scn.LSChooseCard(scn.GetLSStartingLocation());
		scn.PassForceUseResponses();
		assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("kissWookiee"))); //test1
		scn.PassAllResponses();

		scn.DrainDSForcePileTo(2);
		scn.DSPass();
		scn.LSDeployCard(scn.GetLSCard("trooper2"));
		scn.LSChooseCard(scn.GetLSStartingLocation());
		scn.PassForceUseResponses();
		assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("kissWookiee"))); //test2
		assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));
	}

	@Test
	public void IdJustAsSoonKissAWookieeMayReturnAWeaponButNotAnEffect() {
		var scn = GetScenario();
		//test1: not playable when an Effect was just deployed
		//test2: returns a just deployed weapon

		var interrupt = scn.GetDSCard("kissWookiee");
		var blaster = scn.GetLSCard("blaster");
		var effect = scn.GetLSCard("effect");
		var trooper = scn.GetLSCard("trooper1");

		scn.StartGame();
		scn.MoveCardsToDSHand(interrupt);
		scn.MoveCardsToLSHand(blaster, effect);
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.EnsureLSForcePile(4);
		scn.EnsureDSForcePile(3);
		scn.LSDeployCard(effect);
		scn.PassAllResponses();
		assertInZone(Zone.SIDE_OF_TABLE, effect);
		assertTrue(scn.AwaitingDSDeployPhaseActions()); //test1
		scn.DSPass();

		scn.LSDeployCard(blaster);
		scn.LSChooseCard(trooper);
		scn.PassForceUseResponses();
		scn.DSPlayCard(interrupt);
		scn.PassAllResponses();
		assertInHand(blaster); //test2
	}

	@Test
	public void IdJustAsSoonKissAWookieeMayNotReturnYourOwnCard() {
		var scn = GetScenario();

		var dsTrooper = scn.GetDSCard("dsTrooper");

		scn.StartGame();
		scn.MoveCardsToDSHand(scn.GetDSCard("kissWookiee"), dsTrooper);
		scn.SkipToPhase(Phase.DEPLOY);
		scn.EnsureDSForcePile(4);
		scn.DSDeployCard(dsTrooper);
		scn.DSChooseCard(scn.GetDSStartingLocation());
		scn.PassForceUseResponses();

		assertAtLocation(scn.GetDSStartingLocation(), dsTrooper);
		scn.LSPass();
		assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("kissWookiee")));
	}

	@Test
	public void IdJustAsSoonKissAWookieeLetsOnlyOneCardOfSameTitleDeployForFree() {
		var scn = GetScenario();
		//test1: another card of the same title may use the free deployment
		//test2: after that the returned card costs its normal Force

		var trooper1 = scn.GetLSCard("trooper1");
		var trooper2 = scn.GetLSCard("trooper2");

		ReturnTrooperToHand(scn, trooper1);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int forcePile = scn.GetLSForcePileCount();
		scn.LSUseCardAction(trooper2, "Deploy for free");
		scn.LSChooseCard(scn.GetLSStartingLocation());
		scn.PassAllResponses();
		assertAtLocation(scn.GetLSStartingLocation(), trooper2);
		assertEquals(forcePile, scn.GetLSForcePileCount()); //test1

		scn.DSPass();
		assertTrue(scn.LSDeployAvailable(trooper1));
		assertFalse(scn.LSCardActionAvailable(trooper1, "Deploy for free")); //test2
	}

	@Test
	public void IdJustAsSoonKissAWookieeFreeDeploymentIsOnlyOnOpponentsNextTurn() {
		var scn = GetScenario();
		//test1: not in the rest of the turn it was returned
		//test2: not two turns later

		var trooper = scn.GetLSCard("trooper1");

		ReturnTrooperToHand(scn, trooper);
		scn.DSPass();
		assertTrue(scn.LSDeployAvailable(trooper));
		assertFalse(scn.LSCardActionAvailable(trooper, "Deploy for free")); //test1

		scn.SkipToLSTurn();
		scn.SkipToLSTurn(Phase.DEPLOY);
		assertTrue(scn.LSDeployAvailable(trooper));
		assertFalse(scn.LSCardActionAvailable(trooper, "Deploy for free")); //test2
	}

	@Test
	public void IdJustAsSoonKissAWookieeReturnsAStarshipAndThePilotDeployedWithIt() {
		var scn = GetScenario();

		var falcon = scn.GetLSCard("falcon");
		var han = scn.GetLSCard("han");
		var interrupt = scn.GetDSCard("kissWookiee");
		var system = scn.GetDSCard("system");

		scn.StartGame();
		scn.MoveLocationToTable(system);
		scn.MoveCardsToDSHand(interrupt);
		scn.MoveCardsToLSHand(falcon, han);
		scn.EnsureLSForcePile(8);
		scn.EnsureDSForcePile(3);
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSDeployCard(falcon);
		scn.LSChooseCard(han);
		scn.LSChooseCard(system);
		scn.PassForceUseResponses();
		scn.DSPlayCard(interrupt);
		scn.PassAllResponses();

		assertInHand(falcon, han);
	}
}
