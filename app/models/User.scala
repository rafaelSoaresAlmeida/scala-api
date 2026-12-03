package models

import io.swagger.annotations.ApiModel
import io.swagger.annotations.ApiModelProperty
import play.api.libs.json.{Json, OFormat}

@ApiModel(description = "User model")
case class User(
                 @ApiModelProperty(value = "User ID (optional for creation)", example = "1")
                 id: Option[Long] = None,
                 @ApiModelProperty(value = "User name", example = "John Doe", required = true)
                 name: String,
                 @ApiModelProperty(value = "User email", example = "[email protected]", required = true)
                 email: String
               )

object User {
  // Enables automatic conversion between User and JSON
  implicit val format: OFormat[User] = Json.format[User]
}
