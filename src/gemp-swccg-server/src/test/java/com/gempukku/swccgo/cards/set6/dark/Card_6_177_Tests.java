package com.gempukku.swccgo.cards.set6.dark;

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

public class Card_6_177_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("speeder", "3_69");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ax", "6_177");
                    put("guard", "6_105");
                    put("bossk", "4_92");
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
    public void GamorreanAxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ax").getBlueprint();

        assertEquals("Gamorrean Ax", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.AX);
        }});
    }

    @Test
    public void GamorreanAxUsesOneForceToDeployOnYourGamorreanAndAddsOneToPower() {
        var scn = GetScenario();
        var ax = scn.GetDSCard("ax");
        var guard = scn.GetDSCard("guard");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), guard, bossk);
        scn.MoveCardsToDSHand(ax);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        int power = scn.GetPower(guard);
        scn.DSDeployCard(ax);
        assertTrue(scn.DSHasCardChoiceNotAvailable(bossk));
        scn.DSChooseCard(guard);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(guard, ax));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(power + 1, scn.GetPower(guard));
    }

    private boolean hitsWithDestiny(VirtualTableScenario scn, int destiny) {
        var ax = scn.GetDSCard("ax");
        var guard = scn.GetDSCard("guard");
        var chewie = scn.GetLSCard("chewie");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, guard, chewie);
        scn.AttachCardsTo(guard, ax);
        scn.DSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        //ability of 1 may not draw battle destiny otherwise
        assertEquals(1, scn.GetDSBattleDestinyCount());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(ax, "Fire");
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return chewie.isHit();
    }

    @Test
    public void GamorreanAxDrawsBattleDestinyAndHitsForFreeWhenDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        assertFalse(hitsWithDestiny(scn, 2));
        assertTrue(hitsWithDestiny(GetScenario(), 3));
    }
}
