package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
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

public class Card_6_109_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("luke", "1_19");
				}},
				new HashMap<>() {{
					put("jabba", "6_109");
					put("bib", "13_55");
					put("fett", "5_91");
					put("vader", "1_168");
					put("chamber", "6_162");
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
	public void JabbaTheHuttStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("jabba").getBlueprint();
		assertEquals("Jabba The Hutt", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(1, card.getDestiny(), scn.epsilon);
		assertEquals(6, card.getDeployCost(), scn.epsilon);
		assertEquals(3, card.getPower(), scn.epsilon);
		assertEquals(4, card.getAbility(), scn.epsilon);
		assertEquals(7, card.getForfeit(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.ALIEN);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.ALIEN);
			add(Icon.JABBAS_PALACE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.GANGSTER);
			add(Keyword.LEADER);
		}});
		assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
		assertEquals(Species.HUTT, card.getSpecies());
		assertTrue(card.hasPersona(Persona.JABBA));
	}

	private int DeployCost(boolean atTatooine) {
		var scn = GetScenario();
		var jabba = scn.GetDSCard("jabba");
		scn.StartGame();
		scn.MoveCardsToDSHand(jabba);
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(8);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.DSDeployCard(jabba);
		scn.DSChooseCard(atTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
		scn.PassAllResponses();
		assertInZone(Zone.AT_LOCATION, jabba);
		return force - scn.GetDSForcePileCount();
	}

	@Test
	public void JabbaTheHuttDeploysMinusTwoAtTatooine() {
		assertEquals(4, DeployCost(true));
		assertEquals(6, DeployCost(false));
	}

	@Test
	public void JabbaTheHuttNeedsThreeForceToUseHisLandspeed() {
		var scn = GetScenario();
		var jabba = scn.GetDSCard("jabba");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("plaza"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jabba);
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(5);
		scn.SkipToPhase(Phase.MOVE);
		int force = scn.GetDSForcePileCount();
		scn.DSMoveCard(jabba, scn.GetDSCard("plaza"));
		scn.PassAllResponses();
		assertAtLocation(scn.GetDSCard("plaza"), jabba);
		assertEquals(force - 3, scn.GetDSForcePileCount());
	}

	@Test
	public void JabbaTheHuttMayEscortCaptive() {
		var scn = GetScenario();
		var luke = scn.GetLSCard("luke");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("bib"), scn.GetDSCard("fett"), luke);
		scn.CaptureCardWith(scn.GetDSCard("fett"), luke);
		//Jabba is no warrior, and neither is Bib Fortuna
		assertTrue(Filters.canEscortCaptive(luke).accepts(scn.game(), scn.GetDSCard("jabba")));
		assertFalse(Filters.canEscortCaptive(luke).accepts(scn.game(), scn.GetDSCard("bib")));
	}

	@Test
	public void JabbaTheHuttAddsOneToForfeitOfYourOtherAliensWhileAtAudienceChamber() {
		var scn = GetScenario();
		var chamber = scn.GetDSCard("chamber");
		var jabba = scn.GetDSCard("jabba");
		var bib = scn.GetDSCard("bib");
		var vader = scn.GetDSCard("vader");
		scn.StartGame();
		scn.MoveLocationToTable(chamber);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba, bib, vader);
		assertEquals(3, scn.GetForfeit(bib));
		scn.MoveCardsToLocation(chamber, jabba);
		assertEquals(4, scn.GetForfeit(bib));
		assertEquals(8, scn.GetForfeit(vader));
		assertEquals(7, scn.GetForfeit(jabba));
	}

	private VirtualTableScenario Drain(String drainer, boolean atChamber) {
		var scn = GetScenario();
		var chamber = scn.GetDSCard("chamber");
		scn.StartGame();
		scn.MoveLocationToTable(chamber);
		scn.MoveCardsToLocation(atChamber ? chamber : scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(drainer));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSForceDrainAt(scn.GetLSStartingLocation());
		if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
		scn.DSExpectDecision("Optional responses");
		return scn;
	}

	@Test
	public void JabbaTheHuttActivatesOneForceWhenYouForceDrainWithAnAlien() {
		var scn = Drain("bib", true);
		int force = scn.GetDSForcePileCount();
		scn.DSUseCardAction(scn.GetDSCard("jabba"), "Activate 1 Force");
		scn.PassResponses("Optional responses");
		assertEquals(force + 1, scn.GetDSForcePileCount());
	}

	@Test
	public void JabbaTheHuttDoesNotActivateForDrainWithoutAlienOrAwayFromAudienceChamber() {
		var scn = Drain("vader", true);
		assertFalse(scn.DSActionAvailable("Activate 1 Force"));
		var scn2 = Drain("bib", false);
		assertFalse(scn2.DSActionAvailable("Activate 1 Force"));
	}

	@Test
	public void JabbaTheHuttIsImmuneToAttritionLessThanFour() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
		assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("jabba")), scn.epsilon);
	}
}
