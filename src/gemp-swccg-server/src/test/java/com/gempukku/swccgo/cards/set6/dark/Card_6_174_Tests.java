package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_6_174_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_019"); //ability 4
                }},
                new HashMap<>()
                {{
                    put("cannon", "6_174"); //Antipersonnel Laser Cannon
                    put("skiff", "6_173"); //open transport vehicle
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private boolean lukeHitWithDestiny(int destiny) {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var cannon = scn.GetDSCard("cannon");
        var skiff = scn.GetDSCard("skiff");
        var warrior = scn.GetDSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, skiff, luke);
        scn.BoardAsPassenger(skiff, warrior);
        scn.AttachCardsTo(skiff, cannon);
        scn.EnsureDSForcePile(6);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        int force = scn.GetDSForcePileCount();

        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(warrior);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        assertEquals(4, scn.GetDefense(luke));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        return luke.isHit();
    }

    @Test
    public void AntipersonnelLaserCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("Antipersonnel Laser Cannon", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    @Test
    public void AntipersonnelLaserCannonHitsWhenDestinyPlusTwoIsMoreThanDefenseValue() {
        assertTrue(lukeHitWithDestiny(3));
    }

    @Test
    public void AntipersonnelLaserCannonMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        assertFalse(lukeHitWithDestiny(2));
    }
}
