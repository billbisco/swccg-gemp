package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_234_Tests {
	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>()
				{{
					put("rebelReinforcements", "1_106");
                    put("sense", "1_109");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("lsInterrupt", "1_106");
                    put("ship", "1_146");
}},
				new HashMap<>()
				{{
					put("oppressiveEnforcement", "7_234");
					put("tentacle", "2_127");
					put("stormtrooper", "1_194");
					put("cantina", "1_290");
                    put("destroyer", "1_302");
                    put("choke", "1_264");
                    put("vader", "1_168");
                    put("dsSense", "1_267");
                    put("alien", "6_110");
                    put("tie", "1_304");
                    put("system", "1_289");
                    put("alter", "1_234");
}},
				10,
				10,
				StartingSetup.DefaultLSSpaceSystem,
				StartingSetup.DefaultDSSpaceSystem,
				StartingSetup.NoLSStartingInterrupts,
				StartingSetup.NoDSStartingInterrupts,
				StartingSetup.NoLSShields,
				StartingSetup.NoDSShields,
				VirtualTableScenario.Open
		);
	}

	private List<String> grabActionTexts(VirtualTableScenario scn) {
		List<String> grabActions = new ArrayList<>();
		for (String text : scn.GetDSAvailableActions()) {
			if (text != null && text.toLowerCase().contains("grab")) {
				grabActions.add(text);
			}
		}
		return grabActions;
	}

	private void StartLSInterruptSoTentacleCanRespond(VirtualTableScenario scn, boolean oppressiveEnforcementOnTable) {
		var cantina = scn.GetDSCard("cantina");
		var stormtrooper = scn.GetDSCard("stormtrooper");
		var rebelReinforcements = scn.GetLSCard("rebelReinforcements");
		var tentacle = scn.GetDSCard("tentacle");
		var oe = scn.GetDSCard("oppressiveEnforcement");

		scn.MoveCardsToLSHand(rebelReinforcements);
		scn.MoveCardsToDSHand(tentacle);

		scn.StartGame();
		scn.MoveLocationToTable(cantina);
		scn.MoveCardsToLocation(cantina, stormtrooper);
		scn.LSActivateForceCheat(2);
		scn.DSActivateForceCheat(8);

		if (oppressiveEnforcementOnTable) {
			scn.MoveCardsToDSSideOfTable(oe);
			assertEquals(Zone.SIDE_OF_TABLE, oe.getZone());
		}

		scn.SkipToLSTurn(Phase.CONTROL);
		assertTrue(scn.LSCardActionAvailable(rebelReinforcements));
		scn.LSPlayCard(rebelReinforcements);
		scn.DSPass();
		scn.LSPass();
	}

	@Test
	public void OppressiveEnforcementOffersFreeAndPrintedImmediateEffectActions() {
		var scn = GetScenario();
		var tentacle = scn.GetDSCard("tentacle");

		StartLSInterruptSoTentacleCanRespond(scn, true);

		assertTrue(scn.DSCardActionAvailable(tentacle));
		List<String> grabs = grabActionTexts(scn);
		assertEquals(2, grabs.size());
		assertTrue(grabs.get(0).toLowerCase().contains("for free"));
		assertTrue(grabs.get(1).contains("for 1 Force"));
		assertTrue(scn.DSCardActionAvailable(tentacle, "for free"));
		assertTrue(scn.DSCardActionAvailable(tentacle, "for 1 Force"));
	}

	@Test
	public void OppressiveEnforcementForceZeroOffersOnlyFreeImmediateEffectAction() {
		var scn = GetScenario();
		var tentacle = scn.GetDSCard("tentacle");
		var oe = scn.GetDSCard("oppressiveEnforcement");
		var cantina = scn.GetDSCard("cantina");
		var stormtrooper = scn.GetDSCard("stormtrooper");
		var rebelReinforcements = scn.GetLSCard("rebelReinforcements");

		scn.MoveCardsToLSHand(rebelReinforcements);
		scn.MoveCardsToDSHand(tentacle);

		scn.StartGame();
		scn.MoveLocationToTable(cantina);
		scn.MoveCardsToLocation(cantina, stormtrooper);
		scn.MoveCardsToDSSideOfTable(oe);

		// SkipTo runs activate phases (refills Force). Drain DS Force after SkipTo, before the grab window.
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.DSUseForceCheat(scn.GetDSForcePileCount());
		assertEquals(0, scn.GetDSForcePileCount());
		scn.LSActivateForceCheat(2);

		assertTrue(scn.LSCardActionAvailable(rebelReinforcements));
		scn.LSPlayCard(rebelReinforcements);
		scn.DSPass();
		scn.LSPass();

		assertEquals(0, scn.GetDSForcePileCount());
		List<String> grabs = grabActionTexts(scn);
		assertEquals(1, grabs.size());
		assertTrue(grabs.get(0).toLowerCase().contains("for free"));
		assertTrue(scn.DSCardActionAvailable(tentacle, "for free"));
		assertFalse(scn.DSCardActionAvailable(tentacle, "for 1 Force"));
	}

    @Test
    public void OppressiveEnforcementStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("oppressiveEnforcement").getBlueprint();
        
        assertEquals("Oppressive Enforcement", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OppressiveEnforcementAddsOneToDestinyOfYourImperialCapitalStarships() {
        var scn = GetScenario();
        //test1: a Star Destroyer (destiny 1) drawn for battle destiny counts as 2 with the Effect on table
        //test2: without the Effect it counts as 1
        //test3: an Imperial starfighter gets nothing

        assertEquals(1, BattleDestinyWith(GetScenario(), "destroyer", false)); //test2
        assertEquals(2, BattleDestinyWith(GetScenario(), "destroyer", true)); //test1
        assertEquals(1, BattleDestinyWith(GetScenario(), "tie", true)); //test3
    }

    /** Jquille and a stormtrooper draw the named card for battle destiny; returns Dark Side's total. */
    private int BattleDestinyWith(VirtualTableScenario scn, String card, boolean oppressiveEnforcementOnTable) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (oppressiveEnforcementOnTable)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("oppressiveEnforcement"));
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(card));
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    /** Dark Side plays Physical Choke on a Rebel Trooper and Luke's player cancels it with Sense. */
    private void SenseCancelsPhysicalChoke(VirtualTableScenario scn, boolean oppressiveEnforcementOnTable) {
        var choke = scn.GetDSCard("choke");
        var sense = scn.GetLSCard("sense");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (oppressiveEnforcementOnTable)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("oppressiveEnforcement"));
        scn.MoveCardsToDSHand(choke);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.DSPlayCard(choke);
        scn.DSChooseCard(trooper);
        scn.LSPlayCard(sense);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(site, trooper);
    }

    @Test
    public void OppressiveEnforcementPlacesYourCardCanceledBySenseInUsedPile() {
        var scn = GetScenario();
        //test1: with the Effect, the canceled Lost Interrupt goes to Used Pile
        //test2: without it, to Lost Pile

        SenseCancelsPhysicalChoke(scn, true);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("choke")); //test1

        scn = GetScenario();
        SenseCancelsPhysicalChoke(scn, false);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("choke")); //test2
    }

    @Test
    public void OppressiveEnforcementDoesNotSaveOpponentsCardCanceledByYourSense() {
        var scn = GetScenario();
        var interrupt = scn.GetLSCard("lsInterrupt");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("oppressiveEnforcement"));
        scn.MoveCardsToLSHand(interrupt);
        scn.MoveCardsToDSHand(scn.GetDSCard("dsSense"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.LSPlayCard(interrupt);
        scn.PassResponses("Use 1 Force");
        scn.DSPlayCard(scn.GetDSCard("dsSense"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, interrupt);
    }


}
