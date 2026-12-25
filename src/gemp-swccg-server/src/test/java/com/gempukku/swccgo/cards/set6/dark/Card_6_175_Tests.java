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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_175_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "2_3");
                    put("droid", "1_18");
                }},
                new HashMap<>() {{
                    put("gun", "6_175");
                    put("dengar", "4_100");
                    put("bossk", "4_92");
                    put("vader", "1_168");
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
    public void DengarsModifiedRiotGunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gun").getBlueprint();

        assertEquals("Dengar's Modified Riot Gun", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int forceUsedToDeployOn(VirtualTableScenario scn, String name) {
        var gun = scn.GetDSCard("gun");
        var vader = scn.GetDSCard("vader");
        var bearer = scn.GetDSCard(name);

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bearer, vader);
        scn.MoveCardsToDSHand(gun);
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(gun);
        assertTrue(scn.DSHasCardChoiceNotAvailable(vader));
        scn.DSChooseCard(bearer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bearer, gun));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DengarsModifiedRiotGunDeploysOnDengarForTwoOrOtherBountyHunterForFive() {
        var scn = GetScenario();
        assertEquals(2, forceUsedToDeployOn(scn, "dengar"));
        assertEquals(5, forceUsedToDeployOn(GetScenario(), "bossk"));
    }

    private PhysicalCardImpl fireAtLuke(VirtualTableScenario scn, int destiny) {
        var gun = scn.GetDSCard("gun");
        var dengar = scn.GetDSCard("dengar");
        var luke = scn.GetLSCard("luke");
        var droid = scn.GetLSCard("droid");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, dengar, luke, droid);
        scn.AttachCardsTo(dengar, gun);
        scn.DSActivateForceCheat(4);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(gun, "Fire");
        assertTrue(scn.DSHasCardChoiceNotAvailable(droid));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        return luke;
    }

    @Test
    public void DengarsModifiedRiotGunCapturesWhenDestinyPlusThreeExceedsDefenseValue() {
        var scn = GetScenario();
        var dengar = scn.GetDSCard("dengar");

        //Luke's ability is 4
        fireAtLuke(scn, 2);
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isCaptive());

        var luke2 = fireAtLuke(GetScenario(), 1);
        assertFalse(luke2.isCaptive());
    }
}
