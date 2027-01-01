package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_032o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("core", "13_32o");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("pistol", "5_90");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("stormtrooper", "1_194");
                    put("blaster", "1_317");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void NabooTheedPalaceGeneratorCorePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("core").getBlueprint();

        assertEquals("Naboo: Theed Palace Generator Core", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
    }

    @Test
    public void NabooTheedPalaceGeneratorCorePrintedForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("core"));
        assertEquals(3, scn.GetLSIconsOnLocation(scn.GetLSCard("core")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("core")));
    }

    /** Vader's Lightsaber hits the Rebel with a total destiny of 8. */
    private VirtualTableScenario HitRebel(String rebel, boolean here) {
        var scn = GetScenario();
        var core = scn.GetLSCard("core");
        var site = here ? core : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveCardsToLocation(site, scn.GetLSCard(rebel), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard(rebel), scn.GetLSCard("pistol"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard(rebel));
        scn.PassAllResponses();
        if (here && !rebel.equals("obi")) {
            // Light Side chooses the order of the two cards in Used Pile
            scn.LSChooseCard(scn.GetLSCard("pistol"));
            scn.PassAllResponses();
        }
        return scn;
    }

    @Test
    public void NabooTheedPalaceGeneratorCorePrintedPlacesLightSideCharacterAboutToBeHitInUsedPile() {
        var scn = HitRebel("luke", true);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("luke"), scn.GetLSCard("pistol"));
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void NabooTheedPalaceGeneratorCorePrintedDoesNotAffectAbilityFiveOrMoreOrOtherSites() {
        var strong = HitRebel("obi", true);
        assertAtLocation(strong.GetLSCard("core"), strong.GetLSCard("obi"));
        assertTrue(strong.GetLSCard("obi").isHit());
        var elsewhere = HitRebel("luke", false);
        assertAtLocation(elsewhere.GetDSStartingLocation(), elsewhere.GetLSCard("luke"));
        assertTrue(elsewhere.GetLSCard("luke").isHit());
    }

    @Test
    public void NabooTheedPalaceGeneratorCorePrintedPlacesDarkSideCharacterAboutToBeHitInUsedPile() {
        var scn = GetScenario();
        var core = scn.GetLSCard("core");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveCardsToLocation(core, scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("pistol"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("blaster"));
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(core);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("pistol"));
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("stormtrooper"), scn.GetDSCard("blaster"));
    }
}
