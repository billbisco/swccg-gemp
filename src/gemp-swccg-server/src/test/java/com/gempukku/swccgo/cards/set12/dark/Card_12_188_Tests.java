package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_12_188_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("speeder", "1_149");
                }},
                new HashMap<>() {{
                    put("blaster", "12_188");
                    put("warrior", "1_194");
                    put("droid", "14_80");
                    put("aksMoe", "12_97");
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
    public void NabooBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("blaster").getBlueprint();

        assertEquals("Naboo Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void NabooBlasterDeploysForOneForceOnWarriorOrBattleDroidOnly() {
        var scn = GetScenario();
        var blaster = scn.GetDSCard("blaster");
        var warrior = scn.GetDSCard("warrior");
        var droid = scn.GetDSCard("droid");
        var aksMoe = scn.GetDSCard("aksMoe");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, warrior, droid, aksMoe);
        scn.MoveCardsToDSHand(blaster);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(blaster);
        assertTrue(scn.DSHasCardChoicesAvailable(warrior, droid));
        assertTrue(scn.DSHasCardChoiceNotAvailable(aksMoe));
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(droid, blaster));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    private boolean HitsLukeWithDestiny(int destiny) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var warrior = scn.GetDSCard("warrior");
        var blaster = scn.GetDSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, luke);
        scn.AttachCardsTo(warrior, blaster);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return luke.isHit();
    }

    @Test
    public void NabooBlasterHitsWhenDestinyPlusOneExceedsDefenseValue() {
        //Luke's defense value is his ability of 4
        assertFalse(HitsLukeWithDestiny(3));
        assertTrue(HitsLukeWithDestiny(4));
    }

    @Test
    public void NabooBlasterMayTargetAVehicle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var speeder = scn.GetLSCard("speeder");
        var blaster = scn.GetDSCard("blaster");
        var warrior = scn.GetDSCard("warrior");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, warrior, speeder, trooper);
        scn.BoardAsPilot(speeder, luke);
        scn.AttachCardsTo(warrior, blaster);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DSUseCardAction(blaster, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(speeder, trooper));
    }
}
