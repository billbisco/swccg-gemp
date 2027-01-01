package com.gempukku.swccgo.cards.set8.light;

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

public class Card_8_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "8_84");
                    put("beezer", "8_4");
                    put("luke", "1_19");
                    put("sentry", "8_11");
                    put("trooper", "1_28");
                    put("perimeter", "3_56");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("stormtrooper", "1_194");
                    put("north", "3_149");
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
    public void A280SharpshooterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rifle").getBlueprint();

        assertEquals("A280 Sharpshooter Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RIFLE);
        }});
    }

    @Test
    public void A280SharpshooterRifleUsesTwoForceToDeployOnYourScoutWarrior() {
        var scn = GetScenario();
        var rifle = scn.GetLSCard("rifle");
        var beezer = scn.GetLSCard("beezer");
        var luke = scn.GetLSCard("luke");
        var sentry = scn.GetLSCard("sentry");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), beezer, luke, sentry);
        scn.MoveCardsToLSHand(rifle);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(rifle);
        assertTrue(scn.LSHasCardChoicesNotAvailable(luke, sentry));
        scn.LSChooseCard(beezer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(beezer, rifle));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    private boolean hitsBossk(VirtualTableScenario scn, int destiny, boolean fromAdjacentSite, boolean alone) {
        var rifle = scn.GetLSCard("rifle");
        var beezer = scn.GetLSCard("beezer");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var perimeter = scn.GetLSCard("perimeter");
        var bossk = scn.GetDSCard("bossk");
        var north = scn.GetDSCard("north");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(north);
        scn.MoveCardsToLocation(north, bossk, luke);
        var from = fromAdjacentSite ? perimeter : north;
        scn.MoveCardsToLocation(from, beezer);
        if (!alone) {
            scn.MoveCardsToLocation(from, trooper);
        }
        scn.AttachCardsTo(beezer, rifle);
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(north);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(bossk);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return bossk.isHit();
    }

    @Test
    public void A280SharpshooterRifleAddsTwoOnlyWhenWarriorIsAloneAndTargetIsAtAdjacentSite() {
        var scn = GetScenario();
        //Bossk's ability is 2
        assertTrue(hitsBossk(scn, 1, true, true));
        assertFalse(hitsBossk(GetScenario(), 1, true, false));
        assertFalse(hitsBossk(GetScenario(), 2, false, false));
        assertTrue(hitsBossk(GetScenario(), 3, false, false));
    }
}
