package com.gempukku.swccgo.cards.set8.dark;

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

public class Card_8_178_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("trooper", "1_28");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("cannon", "8_178");
                    put("scout", "8_171");
                    put("walker", "3_155");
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
    public void ATSTDualCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("AT-ST Dual Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANNON);
        }});
    }

    @Test
    public void ATSTDualCannonUsesOneForceToDeployOnYourATST() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var scout = scn.GetDSCard("scout");
        var walker = scn.GetDSCard("walker");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scout, walker);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannon);
        assertTrue(scn.DSHasCardChoiceNotAvailable(walker));
        scn.DSChooseCard(scout);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scout, cannon));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ATSTDualCannonAddsOneAgainstCharacterAndFiresRepeatedlyForTwoForce() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var scout = scn.GetDSCard("scout");
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scout, chewie, trooper);
        scn.AttachCardsTo(scout, cannon);
        scn.DSActivateForceCheat(5);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);

        //test1: destiny 1 + 1 equals Chewbacca's ability of 2, which does not hit
        scn.PrepareDSDestiny(1);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertFalse(chewie.isHit()); //test1
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1

        //test2: fired again for 2 Force; destiny 1 + 1 exceeds the trooper's ability of 1
        scn.PrepareDSDestiny(1);
        scn.DSChooseYes();
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(trooper.isHit()); //test2
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void ATSTDualCannonAddsNothingAgainstVehicle() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var scout = scn.GetDSCard("scout");
        var speeder = scn.GetLSCard("speeder");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scout, speeder);
        scn.AttachCardsTo(scout, cannon);
        scn.DSActivateForceCheat(5);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        //destiny 4 equals the defense value of 4
        assertEquals(4, scn.GetDefense(speeder));
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(speeder);
        scn.PassAllResponses();
        assertFalse(speeder.isHit());
    }
}
