package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_1_037_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("station", "1_37");
					put("vaporator", "1_41");
				}},
				new HashMap<>() {{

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
	public void HydroponicsStationStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("station").getBlueprint();
		assertEquals("Hydroponics Station", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.DEVICE);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.DEVICE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.DEPLOYS_ON_LOCATION);
			add(Keyword.DEPLOYS_ON_SITE);
		}});
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.U2, card.getRarity());
	}

	private int DrawnIntoHand(boolean withVaporator) {
		var scn = GetScenario();
		scn.StartGame();
		scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("station"));
		if (withVaporator) scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("vaporator"));
		scn.SkipToLSTurn();
		int hand = scn.GetLSHandCount();
		scn.LSChooseAction("Activate Force");
		scn.LSDecided(3);
		for (int i = 0; i < 40 && scn.GetCurrentPhase() == Phase.ACTIVATE; i++) {
			if (scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Draw activated Force into hand")) scn.LSChooseAction("Draw activated Force into hand");
			else if (scn.DSDecisionAvailable("Choose amount of Force to allow opponent to activate")) scn.DSDecided(3);
			else if (scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose Activate action")) break;
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
		return scn.GetLSHandCount() - hand;
	}

	@Test
	public void HydroponicsStationDeploysOnExteriorTatooineSiteForOneForce() {
		var scn = GetScenario();
		var station = scn.GetLSCard("station");
		scn.StartGame();
		scn.MoveCardsToLSHand(station);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int force = scn.GetLSForcePileCount();
		scn.LSDeployCard(station);
		assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
		scn.LSChooseCard(scn.GetDSStartingLocation());
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), station));
		assertEquals(force - 1, scn.GetLSForcePileCount());
	}

	@Test
	public void HydroponicsStationDrawsSecondActivatedForceIntoHandWithVaporator() {
		assertEquals(2, DrawnIntoHand(true));
	}

	@Test
	public void HydroponicsStationDrawsFirstActivatedForceIntoHand() {
		assertEquals(1, DrawnIntoHand(false));
	}
}
