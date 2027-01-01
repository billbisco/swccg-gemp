package com.gempukku.swccgo.cards.set7.light;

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
import com.gempukku.swccgo.common.*;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Uh-oh! */
public class Card_7_079_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("uhoh", "7_79"); // Uh-oh!
                    put("chamber", "6_81"); // Jabba's Palace: Audience Chamber
                    put("cavern", "6_82"); // Jabba's Palace: Entrance Cavern
                    put("boShuda", "6_54"); // Bo Shuda
                    put("saurin", "2_20"); // Saurin
                    put("boshek", "1_4"); // BoShek
                    put("luke", "1_19"); // Luke Skywalker
                    put("scramble", "4_37"); // Scramble
                }},
                new HashMap<>() {{
                    put("expand", "1_215"); // Expand The Empire
                    put("alter", "1_234"); // Alter
                    put("vader", "1_168"); // Darth Vader
                    put("rodian", "2_104"); // Rodian
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UhOhStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("uhoh").getBlueprint();

        assertEquals("Uh-oh!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Audience Chamber and Entrance Cavern, Uh-oh! on table; a Rebel is at one of the two sites or elsewhere. */
    private VirtualTableScenario GetPalaceScenario(boolean rebel) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveLocationToTable(scn.GetLSCard("cavern"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("uhoh"));
        scn.MoveCardsToLocation(rebel ? scn.GetLSCard("cavern") : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        return scn;
    }

    private int GetPaidDeployCost(boolean rebel, String name, boolean palace) {
        var scn = GetPalaceScenario(rebel);
        var card = scn.GetDSCard(name);
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, palace ? scn.GetLSCard("chamber") : scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void UhohMakesImperialsDeployPlusTwoToJabbasPalaceSitesWithoutRebelsThere() {
        // Stormtrooper prints deploy 1, Rodian 2
        assertEquals(1 + 2, GetPaidDeployCost(false, "filler-01", true));
        assertEquals(1, GetPaidDeployCost(true, "filler-01", true));
        assertEquals(1, GetPaidDeployCost(false, "filler-01", false));
        assertEquals(2, GetPaidDeployCost(false, "rodian", true));
    }

    @Test
    public void UhohAddsOneToForfeitOfYourNonUniqueAliensAtJabbasPalaceSitesWithoutRebelsThere() {
        var scn = GetPalaceScenario(false);
        var saurin = scn.GetLSCard("saurin");
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), saurin, scn.GetLSCard("boshek"), scn.GetDSCard("rodian"));
        assertEquals(3 + 1, scn.GetForfeit(saurin));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("boshek"))); // unique
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("rodian"))); // the opponent's

        scn.MoveCardsToLocation(scn.GetLSCard("cavern"), scn.GetLSCard("luke"));
        assertEquals(3, scn.GetForfeit(saurin));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), saurin);
        assertEquals(3, scn.GetForfeit(saurin));
    }

    @Test
    public void UhohKeepsBoShudaFromBeingCanceledWithoutRebelsAtJabbasPalaceSites() {
        for (boolean rebel : new boolean[]{false, true}) {
            var scn = GetPalaceScenario(rebel);
            var boShuda = scn.GetLSCard("boShuda");
            scn.AttachCardsTo(scn.GetLSCard("chamber"), boShuda);
            // Bo Shuda is canceled if the opponent occupies its site without an alien
            scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetDSFiller(1));
            scn.SkipToPhase(Phase.CONTROL);
            if (rebel)
                assertInZone(Zone.TOP_OF_LOST_PILE, boShuda);
            else
                assertTrue(scn.IsAttachedTo(scn.GetLSCard("chamber"), boShuda));
        }
    }

    @Test
    public void UhohIsImmuneToAlter() {
        var scn = GetPalaceScenario(false);
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("scramble"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("scramble")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("uhoh")));
    }

    @Test
    public void UhohCancelsExpandTheEmpireOnlyAtJabbasPalaceSitesWithoutRebelsThere() {
        //test1: at the Audience Chamber
        //test2: at the Audience Chamber, with a Rebel at another Jabba's Palace site
        //test3: at another site
        for (int test = 1; test <= 3; ++test) {
            var scn = GetPalaceScenario(test == 2);
            var expand = scn.GetDSCard("expand");
            var site = test == 3 ? scn.GetDSStartingLocation() : scn.GetLSCard("chamber");
            scn.AttachCardsTo(site, expand);
            scn.SkipToPhase(Phase.CONTROL);
            if (test == 1)
                assertInZone(Zone.TOP_OF_LOST_PILE, expand);
            else
                assertTrue(scn.IsAttachedTo(site, expand));
        }
    }
}
