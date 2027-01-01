package com.gempukku.swccgo.cards.set3.light;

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

/** Surface Defense Cannon */
public class Card_3_080o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_80o");
                    put("falcon", "1_143"); // Millennium Falcon
                    put("ywing", "1_147"); // Y-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                    put("bay", "1_129"); // Docking Bay 94
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("pike", "9_179"); // Force Pike
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void SurfaceDefenseCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Surface Defense Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
            add(Keyword.CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    private int GetForceUsedToDeployOn(String starfighter) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard(starfighter));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard(starfighter));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(starfighter), scn.GetLSCard("card")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SurfaceDefenseCannonPrintedUsesOneForceToDeployOnStarfighterOrIsFreeOnFalcon() {
        assertEquals(1, GetForceUsedToDeployOn("ywing"));
        assertEquals(0, GetForceUsedToDeployOn("falcon"));
    }

    private boolean Hits(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("falcon"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("pike"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetLSCard("bay"));
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn.GetDSCard("trooper").isHit();
    }

    @Test
    public void SurfaceDefenseCannonPrintedHitsCharacterAtSameSiteIfDestinyPlusOneIsMoreThanAbility() {
        assertTrue(Hits(1));
        assertFalse(Hits(0));
    }
}
