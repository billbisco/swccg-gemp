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

public class Card_1230_059B_Tests {
    protected VirtualTableScenario GetScenario() {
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

    @Test
    public void StatsIconsAndKeywordsAreCorrect() {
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
    public void Gameplay() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToDSHand(saber);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(saber));
        scn.DSPlayCard(saber);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(vader, saber.getAttachedTo());
    }

    /** Vader's lightsaber draws these three destinies against the target. */
    private VirtualTableScenario Fire(String target, int first, int second, int third) {
        var scn = GetScenario();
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

    @Test
    public void DarthVadersLightsaberMissesWhenTotalOfTwoIsNotMoreThanDefenseValue() {
        var scn = Fire("luke", 2, 1, 2);
        scn.DSChooseCards(scn.GetDSDestiny(2), scn.GetDSDestiny(1));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("luke").isHit());
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("interrupt"));
    }

    @Test
    public void DarthVadersLightsaberMayPlaceOneInterruptFromOpponentsLostPileOutOfPlayWhenItHits() {
        var scn = Fire("obi", 5, 0, 4);
        ChooseHighestTwo(scn, 5, 4);
        for (int i = 0; i < 20 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("saber"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Place Interrupt from Lost Pile out of play");
        scn.PassAllResponses();
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetLSFiller(1)));
        scn.DSChooseCard(scn.GetLSCard("interrupt"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("interrupt"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("interrupt2"));
        assertTrue(scn.GetLSCard("obi").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("obi")));
    }

    private VirtualTableScenario ForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 4 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("saber"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void DarthVadersLightsaberMayAddOneToForceDrain() {
        var scn = ForceDrain();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void DarthVadersLightsaberForceDrainBonusMayBeDeclined() {
        var scn = ForceDrain();
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
