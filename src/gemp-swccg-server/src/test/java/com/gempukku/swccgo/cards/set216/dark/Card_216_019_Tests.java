package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_216_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                    put("alderaan", "1_121");
                }},
                new HashMap<>() {{
                    put("superlaser", "216_19");
                    put("deathStar", "2_143");
                    put("ignition", "2_130");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SuperlaserStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("superlaser").getBlueprint();

        assertEquals("Superlaser", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.DEATH_STAR, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean HitsCorvetteWithDestiny(int destiny, boolean atOrbitedSystem) {
        var scn = GetScenario();
        var deathStar = scn.GetDSCard("deathStar");
        var corvette = scn.GetLSCard("corvette");
        var place = atOrbitedSystem ? scn.GetLSStartingLocation() : deathStar;
        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        deathStar.setSystemOrbited(scn.GetLSStartingLocation().getTitle());
        scn.AttachCardsTo(deathStar, scn.GetDSCard("superlaser"));
        scn.MoveCardsToLocation(place, corvette, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(place);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("superlaser"), "Fire");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
        scn.DSChooseCard(corvette);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return corvette.isHit();
    }

    @Test
    public void SuperlaserHitsACapitalStarshipForFreeWhenDestinyPlusTwoExceedsDefenseValue() {
        assertTrue(HitsCorvetteWithDestiny(3, false));
        assertFalse(HitsCorvetteWithDestiny(2, false));
        assertTrue(HitsCorvetteWithDestiny(3, true));
    }

    private boolean MayPlayCommencePrimaryIgnitionAgainst(String system) {
        var scn = GetScenario();
        var deathStar = scn.GetDSCard("deathStar");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveLocationToTable(deathStar);
        deathStar.setSystemOrbited(scn.GetLSCard(system).getTitle());
        scn.AttachCardsTo(deathStar, scn.GetDSCard("superlaser"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().mayNotBeCanceled(scn.gameState(), scn.GetDSCard("ignition")));
        return scn.DSCardPlayAvailable(scn.GetDSCard("ignition"));
    }

    @Test
    public void SuperlaserMayTargetNoPlanetSystemExceptAlderaan() {
        assertTrue(MayPlayCommencePrimaryIgnitionAgainst("alderaan"));
        assertFalse(MayPlayCommencePrimaryIgnitionAgainst("yavin"));
    }
}
