package com.gempukku.swccgo.cards.set4.dark;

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

/** Zuckuss' Snare Rifle */
public class Card_4_180_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("scurrier", "7_52"); // Scurrier
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("zuckuss", "4_107"); // Zuckuss
                    put("fett", "5_91"); // Boba Fett
                    put("vader", "1_168"); // Darth Vader
                    put("card", "4_180"); // Zuckuss' Snare Rifle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ZuckussSnareRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Zuckuss' Snare Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RIFLE);
        }});
    }

    /** The Force needed to deploy it on this character. */
    private int Deploy(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("zuckuss"), scn.GetDSCard("fett"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(target), scn.GetDSCard("card")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ZuckussSnareRifleDeploysOnZuckussOrForOneForceOnAnotherBountyHunter() {
        assertEquals(0, Deploy("zuckuss"));
        assertEquals(1, Deploy("fett"));
    }

    /** Zuckuss fires at a Rebel Trooper (ability 1) in battle for 2 Force. */
    private boolean Captures(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, scn.GetDSCard("zuckuss"), trooper);
        scn.AttachCardsTo(scn.GetDSCard("zuckuss"), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        if (scn.GetCurrentDecision().getText().contains("aptur") || scn.GetCurrentDecision().getText().contains("eize"))
            scn.DSChooseSeizeCaptive();
        return trooper.isCaptive();
    }

    @Test
    public void ZuckussSnareRifleCapturesACharacterWhenDestinyMinusOneIsGreaterThanDefenseValue() {
        assertFalse(Captures(1 + 1));
        assertTrue(Captures(1 + 2));
    }

    /** Zuckuss attacks a Scurrier and fires at it. */
    private boolean KillsScurrier(int aboveDefenseValue) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var scurrier = scn.GetLSCard("scurrier");
        scn.MoveCardsToLocation(site, scn.GetDSCard("zuckuss"), scurrier);
        scn.AttachCardsTo(scn.GetDSCard("zuckuss"), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "attack");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(scn.GetDefense(scurrier) + aboveDefenseValue);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scurrier);
        scn.PassAllResponses();
        return !scurrier.getZone().isInPlay();
    }

    @Test
    public void ZuckussSnareRifleKillsACreatureWhenDestinyPlusOneIsGreaterThanDefenseValue() {
        assertFalse(KillsScurrier(-1));
        assertTrue(KillsScurrier(0));
    }
}
