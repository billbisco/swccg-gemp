package com.gempukku.swccgo.cards.set1.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_48");
                    put("rebel", "1_28");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("blaster2", "1_317");
                    put("blaster3", "1_317");
                }},
                60, 60,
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
    public void DisarmedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Disarmed", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DISARMING_CARD);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    private void setUp(VirtualTableScenario scn) {
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var blaster2 = scn.GetDSCard("blaster2");
        var card = scn.GetLSCard("card");
        var blaster3 = scn.GetDSCard("blaster3");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, rebel, vader, trooper);
        scn.AttachCardsTo(vader, blaster, blaster2);
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToDSHand(blaster3);
    }

    @Test
    public void DisarmedDisarmsArmedOpponentsCharacterAndKeepsItFromCarryingWeapons() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var rifle = scn.GetLSCard("rifle");
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");
        var blaster2 = scn.GetDSCard("blaster2");
        var blaster3 = scn.GetDSCard("blaster3");

        setUp(scn);
        scn.AttachCardsTo(rebel, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(card);
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        assertFalse(scn.LSHasCardChoiceAvailable(trooper));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, card));
        assertInZone(Zone.LOST_PILE, blaster, blaster2);
        assertEquals(5, scn.GetPower(vader));
        assertTrue(scn.IsAttachedTo(rebel, rifle));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(blaster3);
        assertTrue(scn.DSHasCardChoiceAvailable(trooper));
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
    }

    @Test
    public void DisarmedNotPlayableUnlessYouAlsoHaveACharacterWithAWeaponThere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        setUp(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(card));
    }

    @Test
    public void DisarmedPlayableInOpponentsControlPhaseButNotInDeployPhase() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var rifle = scn.GetLSCard("rifle");
        var card = scn.GetLSCard("card");
        var vader = scn.GetDSCard("vader");

        setUp(scn);
        scn.AttachCardsTo(rebel, rifle);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCardAndPassResponses(card, vader);
        assertTrue(scn.IsAttachedTo(vader, card));
    }

    @Test
    public void DisarmedNotPlayableInDeployPhase() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var rifle = scn.GetLSCard("rifle");
        var card = scn.GetLSCard("card");

        setUp(scn);
        scn.AttachCardsTo(rebel, rifle);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(card));
    }
}
