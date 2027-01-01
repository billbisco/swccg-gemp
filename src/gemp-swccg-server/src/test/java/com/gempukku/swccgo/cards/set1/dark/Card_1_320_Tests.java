package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_320_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("ls_trooper", "1_28");
                    put("ls_droid", "1_12");
                }},
                new HashMap<>() {{
                    put("rifle", "1_320");
                    put("trooper", "1_194");
                    put("droid", "1_175");
                    put("wuher", "1_198");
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
    public void LightRepeatingBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rifle").getBlueprint();

        assertEquals("Light Repeating Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void LightRepeatingBlasterRifleUsesTwoForceToDeployOnYourWarrior() {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var trooper = scn.GetDSCard("trooper");
        var wuher = scn.GetDSCard("wuher");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, wuher);
        scn.MoveCardsToDSHand(rifle);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rifle);
        assertTrue(scn.DSHasCardChoiceNotAvailable(wuher));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, rifle));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void LightRepeatingBlasterRifleFiresRepeatedlyForTwoForceEachWithYourPowerDroidPresent() {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var trooper = scn.GetDSCard("trooper");
        var droid = scn.GetDSCard("droid");
        var chewie = scn.GetLSCard("chewie");
        var ls_trooper = scn.GetLSCard("ls_trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, droid, chewie, ls_trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(6);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        int force = scn.GetDSForcePileCount();

        //test1: destiny 1 + 1 equals Chewbacca's ability of 2
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertFalse(chewie.isHit()); //test1
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1

        //test2: again: destiny 2 + 1 exceeds it
        scn.PrepareDSDestiny(2);
        scn.DSChooseYes();
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertTrue(chewie.isHit()); //test2
        assertEquals(force - 4, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void LightRepeatingBlasterRifleMayNotFireWithoutPowerDroidPresent() {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var trooper = scn.GetDSCard("trooper");
        var droid = scn.GetDSCard("droid");
        var chewie = scn.GetLSCard("chewie");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, chewie);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), droid);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(6);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        assertFalse(scn.DSCardActionAvailable(rifle));
    }
}
