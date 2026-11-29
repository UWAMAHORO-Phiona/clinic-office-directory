import React, { useState } from 'react'

 export default function Button({buttonLabel, action}) {

  return (
    <div>
         <button onClick={action}> {buttonLabel}</button>
    </div>
  )
}