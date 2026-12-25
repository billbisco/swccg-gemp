package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Jawa Ion Gun */
public class Card_2_078o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_78o");
                    put("jawa", "1_12"); // Jawa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("droid", "1_192"); // R1-G4 (Arone-Geefour)
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("pike", "9_179"); // Force Pike
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void JawaIonGunPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jawa Ion Gun", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JAWA_WEAPON);
        }});
    }

    private int GetForceUsedToDeployOn(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard(character));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(character), scn.GetLSCard("card")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void JawaIonGunPrintedUsesOneForceToDeployOnJawaOrThreeOnWarrior() {
        assertEquals(1, GetForceUsedToDeployOn("jawa"));
        assertEquals(3, GetForceUsedToDeployOn("luke"));
    }

    private VirtualTableScenario GetFiredAt(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("droid"));
        scn.AttachCardsTo(scn.GetLSCard("jawa"), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("pike"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void JawaIonGunPrintedStealsDroidIfDestinyPlusOneIsMoreThanForfeit() {
        var scn = GetFiredAt("droid", 3);
        assertEquals(VirtualTableScenario.LS, scn.GetDSCard("droid").getOwner());
        scn = GetFiredAt("droid", 2);
        assertEquals(VirtualTableScenario.DS, scn.GetDSCard("droid").getOwner());
    }

    @Test
    public void JawaIonGunPrintedExcludesNonDroidCharacterFromBattleIfDestinyEqualsAbility() {
        var scn = GetFiredAt("stormtrooper", 1);
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("stormtrooper")));
        scn = GetFiredAt("stormtrooper", 2); //equal to defense value
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("stormtrooper")));
    }
}
