package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** AT-M6 Cannon */
public class Card_225_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                    put("wreckage", "217_39"); // Kef Bir: Oceanic Wreckage
                }},
                new HashMap<>() {{
                    put("card", "225_11"); // AT-M6 Cannon
                    put("atm6", "225_19"); // First Order AT-M6
                    put("walker", "3_157"); // Blizzard Walker
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ATM6CannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("AT-M6 Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANNON);
        }});
    }

    @Test
    public void ATM6CannonDeploysOnYourATM6Only() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("atm6"), scn.GetDSCard("walker"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("walker")));
        scn.DSChooseCard(scn.GetDSCard("atm6"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("atm6"), scn.GetDSCard("card")));
    }

    /** Fires at Luke (defense value 4) in a battle in which a Rebel Trooper also takes part. */
    private VirtualTableScenario Fire(boolean episodeVII, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("wreckage"));
        var site = episodeVII ? scn.GetLSCard("wreckage") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("atm6"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("atm6"), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ATM6CannonHitsTargetForfeitMinusThreeAndOpponentsCharactersThereArePowerMinusOne() {
        var scn = Fire(false, 4);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(7 - 3, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals(3 - 1, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(1 - 1, scn.GetPower(scn.GetLSCard("rebel")));
        assertEquals(7, scn.GetPower(scn.GetDSCard("atm6")));
    }

    @Test
    public void ATM6CannonAddsOneAtEpisodeVIISite() {
        //test1: 3 + 1 does not exceed 4; test2: 3 + 1 + 1 does
        var scn = Fire(false, 3);
        assertFalse(scn.GetLSCard("luke").isHit()); //test1
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel"))); //test1
        scn = Fire(true, 3);
        assertTrue(scn.GetLSCard("luke").isHit()); //test2
    }
}
