package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

public class Card_1230_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("rebel", "1_28");
                    put("interrupt", "1_87");
                    put("weapon", "1_152");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cantina", "1_290");
                    put("tarkin", "1_171");
                    put("saber", "1230_59");
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void DarthVadersLightsaberStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();
        assertEquals("Darth Vader's Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.WEAPON); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{ add(Keyword.LIGHTSABER); }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.VADERS_LIGHTSABER); }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WEAPON);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DarthVadersLightsaberDeploysOnlyOnVader() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(saber);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(saber);
        assertTrue(scn.DSHasCardChoiceAvailable(vader));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tarkin")));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, saber));
    }

    private VirtualTableScenario forceDrainWithVader() {
        var scn = GetScenario();
        var site = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Add 1 to Force drain"));
        return scn;
    }

    @Test
    public void DarthVadersLightsaberMayAddOneToForceDrain() {
        var scn = forceDrainWithVader();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertEquals(3, scn.GetForceDrainTotal());
    }

    @Test
    public void DarthVadersLightsaberDoesNotAddToForceDrainWhenDeclined() {
        var scn = forceDrainWithVader();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertEquals(2, scn.GetForceDrainTotal());
    }

    /** Vader swings at Luke (defense value 4) for free, draws destinies 1, 3 and 5 and chooses two of them. */
    private VirtualTableScenario swingAtLuke(int first, int second) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var saber = scn.GetDSCard("saber");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), saber);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("interrupt"), scn.GetLSCard("weapon"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponsesUntil("weapons segment");
        while (!scn.AwaitingDSWeaponsSegmentActions()) {
            scn.LSPass();
        }
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(5);
        scn.DrainDSForcePileTo(0);
        scn.DSUseCardAction(saber, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("obi")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("rebel")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("Choose 2 destiny");
        assertEquals(3, scn.DSGetCardChoiceCount());
        scn.DSChooseCards(scn.GetDSDestiny(first), scn.GetDSDestiny(second));
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("Optional responses") && !mayPlaceInterrupt(scn); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    private boolean mayPlaceInterrupt(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("Optional responses")
                && scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Place Interrupt from Lost Pile out of play");
    }

    @Test
    public void DarthVadersLightsaberHitsWithTwoOfThreeDestiniesAndPlacesAnInterruptOutOfPlay() {
        var scn = swingAtLuke(1, 5);
        var luke = scn.GetLSCard("luke");
        assertTrue(luke.isHit());
        assertEquals(0, scn.GetForfeit(luke));
        assertTrue(mayPlaceInterrupt(scn));
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Place Interrupt from Lost Pile out of play");
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetLSCard("interrupt")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetLSCard("weapon")));
        scn.DSChooseCard(scn.GetLSCard("interrupt"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("interrupt"));
    }

    @Test
    public void DarthVadersLightsaberLeavesTheLostPileAloneWhenDeclined() {
        var scn = swingAtLuke(3, 5);
        assertTrue(mayPlaceInterrupt(scn));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("interrupt"));
    }

    @Test
    public void DarthVadersLightsaberMissesWhenTotalEqualsDefenseValue() {
        var scn = swingAtLuke(1, 3);
        assertFalse(scn.GetLSCard("luke").isHit());
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        assertFalse(mayPlaceInterrupt(scn));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("interrupt", "1_105");
                    put("interrupt2", "1_109");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("saber", "1230_59");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Vader's lightsaber draws these three destinies against the target. */
    private VirtualTableScenario Fire(String target, int first, int second, int third) {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("interrupt"), scn.GetLSCard("interrupt2"), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(1);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(third);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponsesUntil("Choose 2 destiny");
        return scn;
    }

    @Test
    public void DarthVadersLightsaberHitsAndResetsForfeitWithTwoOfThreeDestinies() {
        var scn = Fire("luke", 2, 0, 3);
        ChooseHighestTwo(scn, 2, 3);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    private void ChooseHighestTwo(VirtualTableScenario scn, int first, int second) {
        scn.DSChooseCards(scn.GetDSDestiny(first), scn.GetDSDestiny(second));
    }
}
