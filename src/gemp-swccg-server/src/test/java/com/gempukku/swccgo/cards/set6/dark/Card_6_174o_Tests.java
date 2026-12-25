package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_6_174o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("armored", "6_19");
                    put("unarmored", "1_19");
                }},
                new HashMap<>() {{
                    put("weapon", "6_174o");
                    put("bearer", "6_173");
                    put("warrior", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void AntipersonnelLaserCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("weapon").getBlueprint();

        assertEquals("Antipersonnel Laser Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
    }

    /** The weapon is fired at the target; the destiny drawn is given. */
    private VirtualTableScenario Fire(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bearer"), scn.GetLSCard(target));
        scn.BoardAsPassenger(scn.GetDSCard("bearer"), scn.GetDSCard("warrior"));
        scn.AttachCardsTo(scn.GetDSCard("bearer"), scn.GetDSCard("weapon"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("weapon"));
        scn.DSChooseCard(scn.GetDSCard("warrior"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void AntipersonnelLaserCannonPrintedHitsWhenTotalIsGreaterThanAbilityWhateverTheArmor() {
        var scn = Fire("armored", 0);
        assertTrue(scn.GetDefense(scn.GetLSCard("armored")) > scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("armored")));
        assertTrue(scn.GetLSCard("armored").isHit());
    }

    @Test
    public void AntipersonnelLaserCannonPrintedMissesWhenTotalEqualsAbility() {
        var scn = Fire("unarmored", 2);
        assertFalse(scn.GetLSCard("unarmored").isHit());
    }
}
